"""Four writes lock the household before their own rows, and the worker only households with something due."""
import subprocess
import time
import uuid


def run(container: str) -> None:
    command = ["docker", "exec", "-i", container, "psql", "-U", "postgres", "-v", "ON_ERROR_STOP=1", "-Atq"]

    def attempt(statement: str) -> subprocess.CompletedProcess:
        return subprocess.run(command, input=statement, capture_output=True, text=True, timeout=15)

    def query(statement: str) -> str:
        result = attempt(statement)
        if result.returncode:
            raise RuntimeError(result.stderr)
        return result.stdout.strip()

    class Session:
        """A connection that stays open, so what it locks stays locked."""

        def __init__(self, statement: str):
            self.process = subprocess.Popen(
                command, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True,
            )
            self.send(statement)

        def send(self, statement: str) -> None:
            self.process.stdin.write(statement + "\n")
            self.process.stdin.flush()

        def wait_for(self, word: str) -> None:
            while self.process.stdout.readline().strip() != word:
                if self.process.poll() is not None:
                    raise RuntimeError(self.process.stderr.read())

        def finish(self, statement: str) -> str:
            output, errors = self.process.communicate(statement + "\n\\q\n", timeout=15)
            if self.process.returncode:
                raise RuntimeError(errors)
            return output

        def close(self) -> None:
            if self.process.poll() is None:
                self.process.kill()
                self.process.wait(timeout=5)

    def wait_until_blocked(label: str) -> None:
        deadline = time.monotonic() + 10
        while time.monotonic() < deadline:
            if query(f"select count(*) from pg_stat_activity where query like '%/* {label} */%' "
                     "and wait_event_type = 'Lock' and pid <> pg_backend_pid();") == "1":
                return
            time.sleep(0.03)
        raise AssertionError(f"{label} did not wait for the household")

    owner, trip, guest, item, goal, entry = (str(uuid.uuid4()) for _ in range(6))
    signed_in = f"set role authenticated; set request.jwt.claim.sub = '{owner}';"
    home = query(f"""
        insert into auth.users(id, email) values('{owner}', 'locks@example.test');
        set request.jwt.claim.sub = '{owner}';
        select public.create_household('Locks', 'EUR', 'UTC');
    """)
    shopping_list = query(f"select id from public.shopping_lists where household_id = '{home}';")
    query(f"""{signed_in}
        select public.save_expense_account('{home}', '{trip}', 'Trip', 'EUR', array['{owner}'::uuid], false, 0);
        select public.save_account_guest('{home}', '{trip}', '{guest}', 'Marta', 0);
        select public.save_shopping_item('{home}', '{item}', '{shopping_list}', 'Milk', '', 'Other', false, false, false, 0);
        select public.save_savings_goal('{home}', '{goal}', 0, 'Sofa', 'home', null, null, false);
        select public.add_savings_entry('{home}', '{goal}', '{entry}', '{owner}', 1000, '', current_date, false);
        select public.save_account_expense(gen_random_uuid(), '{home}', '{home}', 'Rent', 1000, '{owner}', 'Bills',
            (now() at time zone 'UTC')::date, true, '{{"{owner}": 1000}}', 0, 'equal', '{{}}');
    """)
    new_item = f'{{"id": "{uuid.uuid4()}", "list_id": "{shopping_list}", "name": "Eggs"}}'
    take_list = f"select 1 from public.shopping_lists where id = '{shopping_list}' for update nowait;"
    take_trip = f"select 1 from public.expense_accounts where id = '{trip}' for update nowait;"
    # Each call, and the row it used to hold while it waited. They run in this order: the guest is
    # renamed, which makes it version 2, and then removed.
    writes = {
        "insert_shopping_item_after": (f"public.insert_shopping_item_after('{home}', '{new_item}', '{item}')", take_list),
        "reorder_shopping_items": (f"public.reorder_shopping_items('{home}', '{shopping_list}', array['{item}'::uuid])", take_list),
        "save_account_guest": (f"public.save_account_guest('{home}', '{trip}', '{guest}', 'Marta S', 1)", take_trip),
        "remove_account_guest": (f"public.remove_account_guest('{home}', '{trip}', '{guest}', 2)", take_trip),
    }
    open_sessions = []

    def open_session(statement: str) -> Session:
        session = Session(statement)
        open_sessions.append(session)
        return session

    try:
        for name, (call, take_row) in writes.items():
            # Another write of the household is under way, and still needs the list or the account.
            other = open_session(f"begin; select 1 from public.households where id = '{home}' for update; select 'locked';")
            other.wait_for("locked")
            waiting = open_session(f"{signed_in} select {call} /* {name} */;")
            wait_until_blocked(name)
            result = attempt(take_row)
            assert result.returncode == 0, f"{name} holds a row while it waits for the household: {result.stderr}"
            other.finish("commit;")
            waiting.finish("")

        # Deleting an entry reads its amount only once whoever corrects it is done.
        correcting = open_session(f"""{signed_in} begin;
            select public.add_savings_entry('{home}', '{goal}', '{entry}', '{owner}', 5000, '', current_date, false);
            select public.add_savings_entry('{home}', '{goal}', gen_random_uuid(), '{owner}', -2000, '', current_date, false);
            select 'corrected';""")
        correcting.wait_for("corrected")
        deleting = open_session(f"{signed_in} select public.delete_savings_entry('{home}', '{entry}') /* delete_savings_entry */;")
        wait_until_blocked("delete_savings_entry")
        correcting.finish("commit;")
        try:
            deleting.finish("")
        except RuntimeError as error:
            assert "savings.not_enough" in str(error), error
        else:
            raise AssertionError("An entry was deleted from under money that was taken out")

        take_household = f"select 1 from public.households where id = '{home}' for update nowait;"
        worker = open_session("begin; select loom_private.queue_due_work(); select 'worked';")
        worker.wait_for("worked")
        assert attempt(take_household).returncode == 0, "The worker holds a household with nothing due"
        worker.finish("rollback;")
        query(f"update public.recurring_expenses set next_on = (now() at time zone 'UTC')::date where household_id = '{home}';")
        worker = open_session("begin; select loom_private.queue_due_work(); select 'worked';")
        worker.wait_for("worked")
        assert "could not obtain lock" in attempt(take_household).stderr, "The worker must hold a household it books for"
        worker.finish("commit;")

        query(f"{signed_in} select public.delete_household('{home}', 'Locks', gen_random_uuid());")
        print("PostgreSQL: lists and guests lock the household first; the worker holds only households with a bill due.")
    finally:
        for session in open_sessions:
            session.close()
