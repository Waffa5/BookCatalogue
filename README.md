# Lab Task 04 - Book Catalogue: Collections and Dynamic Lists

**Name:** Waffa Ali Zahra
**Roll No:** 2023-SE-20
**Course:** Mobile Application Development Lab
**Instructor:** Engr. Fahad Nisar

## About the app

A book catalogue screen built with Kotlin and Jetpack Compose. It has a
searchable, filterable and sortable lazy list of twelve sample books, a
reading list, and an empty state.

- `Book` is an immutable data class (id, title, author, category, year).
- Search text, category, sort order, reading list (stored as book ids) and
  expanded cards (stored as book ids) are hoisted to the screen and saved
  with `rememberSaveable`, so they survive rotation.
- The visible list is derived from that state and is never stored.
- Cards are stateless and the lazy list is keyed by book id.
- Everything is in `app/src/main/java/com/example/bookcatalogue/MainActivity.kt`.

## Dry-Run Exercise 1: Collection results

| Expression | Predicted result | Actual result |
| --- | --- | --- |
| `count { it.category == "Databases" }` | 4 | 4 |
| `filter { it.year >= 2022 }.map { it.title }` | Android with Compose, SQL in Practice, NoSQL Databases, Algorithms Explained, Query Optimisation | Android with Compose, SQL in Practice, NoSQL Databases, Algorithms Explained, Query Optimisation |
| `any { it.author.startsWith("Z") }` | false | false |
| Books whose title or author contains "data" (ignore case) | 3 (Database Design, Data Structures, NoSQL Databases) | 3 (Database Design, Data Structures, NoSQL Databases) |

## Dry-Run Exercise 2: Trace the screen

| # | Action | Predicted (Showing X of 12, Reading list Y, first card) | Actual app result |
| --- | --- | --- | --- |
| 1 | Add Routing and Switching to reading list | 12, 1, Algorithms Explained | 12, 1, Algorithms Explained |
| 2 | Choose Networks | 3, 1, Network Fundamentals | 3, 1, Network Fundamentals |
| 3 | Type `an` | 1, 1, Routing and Switching | 1, 1, Routing and Switching |
| 4 | Choose All | 6, 1, Algorithms Explained | 6, 1, Algorithms Explained |
| 5 | Choose Newest first | 6, 1, Android with Compose | 6, 1, Android with Compose |
| 6 | Type `zz` | 0, 1, empty state | 0, 1, empty state |
| 7 | Tap Clear filters | 12, 1, Android with Compose | 12, 1, Android with Compose |

Clear filters resets only the search text and the category. The sort order
(Newest first) and the reading list stay as they were.

## Screenshots

### Full list
![Full list](screenshots/full-list.png)

### Filtered list
![Filtered list](screenshots/filtered-list.png)

### Empty state
![Empty state](screenshots/empty-state.png)
