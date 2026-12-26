# Play Store listing

Copy for **Play Console → Grow users → Store presence → Main store listing**, in English
(United States, the default) and Portuguese (Portugal). Every field is within Play's limits
(name 30, short description 80, full description 4000 characters). Screenshots and the feature
graphic are made separately.

Keep the copy true to the shipped app. Play rejects listings that promise missing features, use
ranking or price claims ("best", "#1", "free"), emoji or capitals for emphasis in the title, or
repeated keywords. When a feature changes, update this file in the same pull request.

## App details

| Field | Value |
| --- | --- |
| App name | Loom: Shared Home |
| Category | House & Home |
| Tags (pick up to 5) | Home management, Shopping list, Budget, To-do list, Family |
| Contact email | eytherdeveloper@gmail.com |
| Website | https://loom.eyther.dev |
| Privacy policy | https://loom.eyther.dev/privacy/ |
| Account deletion (Data safety → Data deletion) | https://loom.eyther.dev/delete-account/ |
| Terms of use (not a Play field; link it in the description only if asked) | https://loom.eyther.dev/terms/ |

All four pages were checked live on 2026-12-03: they load and show policy version 2026-11-18 and
the contact email above.
| Ads | No ads |
| Target audience | 18 and over, to match the Terms of use |
| In-app purchases | None |

If "Loom: Shared Home" is refused as too close to an existing app, use **Loom – Home Together**
or **Loom: Household Organiser**.

## English (United States)

### App name (30)

```
Loom: Shared Home
```

### Short description (80)

```
Shopping, shared expenses and chores for the people you live with, in one place.
```

### Full description (4000)

```
Loom brings everything a shared home needs into one app. Housemates, couples and families keep their shopping, shared expenses and chores in one place, always up to date for everyone.

SHOPPING LISTS
• Shared lists for the whole household
• Multiple lists, favourites and grouped items
• Share a list with anyone

SHARED EXPENSES
• Track who paid for what
• Split equally, by shares, by amount or by percentage
• Categories, receipts and recurring bills
• Separate accounts for trips and events, in any currency
• Balances and settling up with MB Way, Revolut, PayPal or IBAN

CHORES
• Tasks with due dates, repeats and reminders
• Assign tasks or take turns

HOUSEHOLD
• Invite members and manage your household
• Member profiles and balances
• Multiple households in one account
• A home screen with your balance, tasks and news

PRIVACY
• No ads
• Analytics and crash reports are off unless you turn them on
• Request account and data deletion at any time

Available in English and European Portuguese, with light and dark themes.

Loom records shared spending. It doesn't move money or connect to your bank.

Privacy policy: https://loom.eyther.dev/privacy/
```

### Release notes

Use the `[Unreleased]` bullets from `CHANGELOG.md`; the release workflow fills this field.

## Portuguese (Portugal)

### Nome da app (30)

```
Loom: Casa Partilhada
```

### Descrição breve (80)

```
Compras, despesas partilhadas e tarefas para quem vive contigo, num só sítio.
```

### Descrição completa (4000)

```
O Loom reúne tudo o que uma casa partilhada precisa numa só app. Colegas de casa, casais e famílias têm as compras, as despesas partilhadas e as tarefas num só sítio, sempre atualizado para todos.

LISTAS DE COMPRAS
• Listas partilhadas por toda a casa
• Várias listas, favoritos e artigos agrupados
• Partilha uma lista com quem quiseres

DESPESAS PARTILHADAS
• Regista quem pagou o quê
• Divide por igual, por partes, por valor ou por percentagem
• Categorias, talões e contas recorrentes
• Contas à parte para viagens e eventos, em qualquer moeda
• Saldos e acertos de contas com MB Way, Revolut, PayPal ou IBAN

TAREFAS
• Tarefas com prazos, repetições e lembretes
• Atribui tarefas ou façam por turnos

CASA
• Convida membros e gere a tua casa
• Perfis e saldos de cada membro
• Várias casas na mesma conta
• Um ecrã inicial com o teu saldo, tarefas e notícias

PRIVACIDADE
• Sem anúncios
• Estatísticas e relatórios de falhas desligados até os ativares
• Pede a eliminação da conta e dos dados quando quiseres

Disponível em português europeu e em inglês, com tema claro e escuro.

O Loom regista as despesas em conjunto. Não movimenta dinheiro nem se liga ao teu banco.

Política de privacidade: https://loom.eyther.dev/privacy/
```

## Slogans

For the feature graphic (1024 × 500), store ads and social posts. None of them is a Play field.

| English | Português |
| --- | --- |
| Life, woven together. | A vida, tecida em conjunto. |
| Life together, sorted. | A vida a dois (ou a cinco), arrumada. |
| Shopping, money and chores for everyone at home. | Compras, contas e tarefas para toda a casa. |
| Who owes who? Loom knows. | Quem deve a quem? O Loom sabe. |
| One home. One app. | Uma casa. Uma app. |
| Split the bills, not the household. | Dividam as contas, não a casa. |

Recommended for the feature graphic: **Life, woven together.** / **A vida, tecida em conjunto.** It
matches the website's headline and plays on the name. **Life together, sorted.** is the plainer
alternative.

## Assets you still need

| Asset | Requirement |
| --- | --- |
| App icon | 512 × 512 PNG, up to 1 MB. Start from `branding/loom-icon.png`. |
| Feature graphic | 1024 × 500 PNG or JPEG, required. |
| Phone screenshots | 2 to 8, 16:9 or 9:16, each side between 320 and 3840 px. 4 or more at 1080 px or wider are needed for some promotional placements. |
| Tablet screenshots | Optional unless the app is offered as tablet-ready. |

Suggested screenshot order, which follows the description:

1. Home: balance, today's tasks and news.
2. A shared shopping list.
3. Money: expense history with category icons.
4. Add expense: amount, categories and the split.
5. Balances and settle up with MB Way, Revolut, PayPal or IBAN.
6. Tasks with turns and reminders.
7. Recurring bills.
8. House: members and invite.

A short caption above each screenshot ("Shop together", "Split without the maths"…) helps them
read at thumbnail size.

## Other Play Console forms

These forms aren't listing copy, but Play checks them before review:

- **Data safety:** follow [data-safety.md](data-safety.md). Its feeds row still mentions "read
  state", which the plain feed no longer stores; drop that phrase when you fill in the form.
- **App access:** every feature needs sign-in, so give reviewers a test account in a household
  that already has a list, expenses and tasks, plus a one-line note on how to open Money and
  Tasks.
- **Content rating:** no violence, gambling or sexual content. The news feed shows third-party RSS
  articles the user chooses, and users can share content with others in their household, so
  answer "yes" to user interaction / shared content.
- **Financial features declaration:** none of the listed financial services. Loom records expenses
  but doesn't provide payments, loans, banking or crypto. Settling up opens a third-party app with
  the amount filled in.
- **Government / news:** not a news app. The feed only reads RSS sources the user adds.
