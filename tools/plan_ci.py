#!/usr/bin/env python3
"""Decide which CI jobs a change needs, and print them as GitHub Actions outputs.

Anything this file does not recognise counts as app code, so a new kind of file is over-tested
rather than missed.
"""
import argparse
import fnmatch
import json
import os
import subprocess

JOBS = ('backend', 'android', 'ios', 'ios_release')

# Nothing here can change the app or the backend. The fast checks still cover all of it.
FAST_CHECKS_ONLY = (
    '*.md', 'docs/*', 'ai/*', '.agents/*', 'branding/*', 'distribution/*', 'legal-site/*', 'tools/tests/*',
    'tools/build_legal_site.py', 'tools/check_legal_site.py', 'tools/website_milestones.py', 'tools/audit_project.py',
    '.github/workflows/legal-pages.yml', '.github/workflows/play-release.yml',
)
BACKEND = ('supabase/*', 'tools/test_database.py')
ANDROID_ONLY = ('androidApp/*', 'tools/check_android_usability.sh', 'tools/verify_android_symbols.py')
IOS_ONLY = (
    'iosApp/*', 'tools/archive_ios_symbols.sh', 'tools/configure_firebase_ios.mjs',
    'tools/resolve_ios_packages.sh',
)
# The release archive takes most of an hour, so a pull request builds it only when it touches these.
IOS_RELEASE = IOS_ONLY + ('*.gradle.kts', 'gradle/*', 'gradle.properties', 'buildsystem/*')
CI_WORKFLOWS = ('ci.yml', 'ci-retarget.yml')
EVERYTHING = tuple(f'.github/workflows/{name}' for name in CI_WORKFLOWS) + ('tools/plan_ci.py',)


def matches(path, patterns):
    return any(fnmatch.fnmatchcase(path, pattern) for pattern in patterns)


def plan(paths, on_main=False, already_tested=False):
    """Returns whether each job should run for the changed paths."""
    jobs = dict.fromkeys(JOBS, False)
    for path in paths:
        if matches(path, EVERYTHING):
            jobs = dict.fromkeys(JOBS, True)
            break
        if matches(path, BACKEND):
            jobs['backend'] = True
            continue
        if matches(path, FAST_CHECKS_ONLY):
            continue
        jobs['android'] |= not matches(path, IOS_ONLY)
        jobs['ios'] |= not matches(path, ANDROID_ONLY)
        jobs['ios_release'] |= matches(path, IOS_RELEASE) and not matches(path, ANDROID_ONLY)
    if on_main:
        jobs['ios_release'] |= jobs['ios']
    # The release archive stays: most pull requests skip it, so this is the first time it is built.
    if already_tested:
        jobs.update(backend=False, android=False, ios=False)
    return jobs


def was_tested(commit, get):
    """True when a pull request already passed CI with exactly these files."""
    tree = get(f'commits/{commit}')['commit']['tree']['sha']
    for pull in get(f'commits/{commit}/pulls'):
        head = pull['head']['sha']
        if get(f'commits/{head}')['commit']['tree']['sha'] != tree:
            continue
        query = f'runs?head_sha={head}&event=pull_request&status=success'
        if any(get(f'actions/workflows/{name}/{query}')['total_count'] for name in CI_WORKFLOWS):
            return True
    return False


def github(path):
    repository = os.environ['GITHUB_REPOSITORY']
    return json.loads(subprocess.check_output(['gh', 'api', f'repos/{repository}/{path}']))


def changed_paths(base, head):
    # Without rename detection, moving a file out of the app still counts as an app change.
    output = subprocess.check_output(['git', 'diff', '--name-only', '--no-renames', '-z', base, head], text=True)
    return [path for path in output.split('\0') if path]


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--event', required=True)
    parser.add_argument('--base', default='')
    parser.add_argument('--head', default='HEAD')
    arguments = parser.parse_args()
    on_main = arguments.event == 'push'
    if arguments.event == 'workflow_dispatch' or not arguments.base.strip('0'):
        jobs = dict.fromkeys(JOBS, True)
    else:
        tested = False
        if on_main:
            try:
                tested = was_tested(arguments.head, github)
            except (subprocess.CalledProcessError, KeyError, ValueError) as error:
                print(f'Testing again: could not look up earlier runs ({error})')
        try:
            jobs = plan(changed_paths(arguments.base, arguments.head), on_main, tested)
        except subprocess.CalledProcessError:
            print('Testing everything: the earlier commit is no longer in the history')
            jobs = dict.fromkeys(JOBS, True)
    lines = [f'{job}={str(needed).lower()}' for job, needed in jobs.items()]
    print('\n'.join(lines))
    if output := os.environ.get('GITHUB_OUTPUT'):
        with open(output, 'a') as file:
            file.write('\n'.join(lines) + '\n')


if __name__ == '__main__':
    main()
