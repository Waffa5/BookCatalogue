package com.example.bookcatalogue

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bookcatalogue.ui.theme.BookCatalogueTheme

// ---------------------------------------------------------------
// 0. THE FRONT DOOR OF THE APP
// ---------------------------------------------------------------

class MainActivity : ComponentActivity() {

    // onCreate runs once when the app starts.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // setContent decides what the app shows on screen.
        setContent {
            // The theme gives the app its colours and text styles.
            BookCatalogueTheme {
                // Surface is the background that fills the whole screen.
                Surface(modifier = Modifier.fillMaxSize()) {
                    // Open the Book Catalogue screen.
                    BookCatalogueScreen()
                }
            }
        }
    }
}

// ---------------------------------------------------------------
// 1. DATA
// ---------------------------------------------------------------

// A "data class" is like a filled-in form: it only holds information.
// Every field is "val", so a Book can never change after it is made
// (this is what "immutable" means).
data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val category: String,
    val year: Int
)

// The two ways the user can sort the list.
enum class SortOrder { TITLE_A_TO_Z, NEWEST_FIRST }

// The exact twelve sample books, in the same order as the lab sheet.
private val books = listOf(
    Book(1, "Kotlin Basics", "Sara Malik", "Programming", 2021),
    Book(2, "Database Design", "Omar Farooq", "Databases", 2019),
    Book(3, "Network Fundamentals", "Hina Aslam", "Networks", 2020),
    Book(4, "Android with Compose", "Danish Ali", "Programming", 2024),
    Book(5, "SQL in Practice", "Sana Javed", "Databases", 2022),
    Book(6, "Clean Code Habits", "Kamran Shah", "Programming", 2018),
    Book(7, "Routing and Switching", "Ayesha Khan", "Networks", 2017),
    Book(8, "Data Structures", "Imran Haider", "Programming", 2020),
    Book(9, "NoSQL Databases", "Rabia Noor", "Databases", 2023),
    Book(10, "Wireless Networks", "Faisal Iqbal", "Networks", 2021),
    Book(11, "Algorithms Explained", "Nadia Rehman", "Programming", 2022),
    Book(12, "Query Optimisation", "Tariq Mehmood", "Databases", 2024)
)

// Names shown on the category chips.
private val categories = listOf("All", "Programming", "Databases", "Networks")

// ---------------------------------------------------------------
// 2. THE SCREEN (this is where all the state lives)
// ---------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookCatalogueScreen(modifier: Modifier = Modifier) {

    // --- STATE (hoisted = kept here in the screen, not inside the cards) ---
    // "rememberSaveable" works like a notebook that survives rotation:
    // when the phone turns, the screen is rebuilt but these values are kept.

    // What the user typed in the search box.
    var searchText by rememberSaveable { mutableStateOf("") }

    // Which category chip is selected.
    var selectedCategory by rememberSaveable { mutableStateOf("All") }

    // Which sort option is selected (Title A to Z is the default).
    var sortOrder by rememberSaveable { mutableStateOf(SortOrder.TITLE_A_TO_Z) }

    // The reading list is stored as a set of book IDs (just numbers),
    // not inside the cards. A set cannot hold the same ID twice.
    var readingListIds by rememberSaveable { mutableStateOf(setOf<Int>()) }

    // IDs of the cards that are currently expanded.
    // We remember the ID (not the position), so the right book stays open
    // even when the list is filtered or sorted (rule R8).
    var expandedIds by rememberSaveable { mutableStateOf(setOf<Int>()) }

    // --- DERIVED LIST (calculated every time, never stored) ---
    // Think of it like a shop window: the shelf (books) never changes,
    // we only choose what to show in the window using the current settings.

    // Remove spaces from the start and end of the search text (rule R2).
    val cleanSearch = searchText.trim()

    val visibleBooks = books
        // Step 1: keep books whose title OR author contains the search text.
        // ignoreCase = true means "Kotlin" and "kotlin" are the same.
        .filter { book ->
            cleanSearch.isEmpty() ||
                    book.title.contains(cleanSearch, ignoreCase = true) ||
                    book.author.contains(cleanSearch, ignoreCase = true)
        }
        // Step 2: keep only the selected category ("All" keeps everything).
        .filter { book ->
            selectedCategory == "All" || book.category == selectedCategory
        }
        // Step 3: sort the result.
        .let { list ->
            when (sortOrder) {
                // Title A to Z, ignoring upper/lower case.
                SortOrder.TITLE_A_TO_Z ->
                    list.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })

                // Newest year first; if years are equal, sort by title (rule R4).
                SortOrder.NEWEST_FIRST ->
                    list.sortedWith(
                        compareByDescending<Book> { it.year }
                            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title }
                    )
            }
        }

    // --- SCREEN LAYOUT ---
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(text = "Book Catalogue", style = MaterialTheme.typography.headlineSmall)

        // Search box (rule R2).
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("Search title or author") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Category chips (rule R3). Scrollable in case the screen is narrow.
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category) }
                )
            }
        }

        // Sort control (rule R4).
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sort:")
            FilterChip(
                selected = sortOrder == SortOrder.TITLE_A_TO_Z,
                onClick = { sortOrder = SortOrder.TITLE_A_TO_Z },
                label = { Text("Title A to Z") }
            )
            FilterChip(
                selected = sortOrder == SortOrder.NEWEST_FIRST,
                onClick = { sortOrder = SortOrder.NEWEST_FIRST },
                label = { Text("Newest first") }
            )
        }

        // Result line (rule R6): X = books visible now, Y = books on reading list.
        Text(
            text = "Showing ${visibleBooks.size} of ${books.size} · Reading list: ${readingListIds.size}",
            style = MaterialTheme.typography.bodyMedium
        )

        // Empty state (rule R7) OR the list.
        if (visibleBooks.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("No books match your search.")
                // Clear filters resets ONLY search and category.
                // Sort order and reading list are left untouched.
                Button(onClick = {
                    searchText = ""
                    selectedCategory = "All"
                }) {
                    Text("Clear filters")
                }
            }
        } else {
            // LazyColumn only builds the cards that are on screen (fast for long lists).
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(
                    items = visibleBooks,
                    // The key is the book ID. It is like a name tag on each card:
                    // when the list changes, Compose knows which card is which,
                    // so an expanded card stays attached to the same book (R8).
                    key = { book -> book.id }
                ) { book ->
                    BookCard(
                        book = book,
                        isExpanded = book.id in expandedIds,
                        isInReadingList = book.id in readingListIds,
                        // Tap on the card: add the ID if missing, remove it if present.
                        onCardClick = {
                            expandedIds = if (book.id in expandedIds) {
                                expandedIds - book.id
                            } else {
                                expandedIds + book.id
                            }
                        },
                        // Add / Remove button: toggle the ID in the reading list (R5).
                        onReadingListToggle = {
                            readingListIds = if (book.id in readingListIds) {
                                readingListIds - book.id
                            } else {
                                readingListIds + book.id
                            }
                        }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------
// 3. THE CARD (stateless: it remembers nothing)
// ---------------------------------------------------------------

// This card only shows what it is given and reports taps upward.
// Like a display board: someone else decides what is written on it.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookCard(
    book: Book,
    isExpanded: Boolean,
    isInReadingList: Boolean,
    onCardClick: () -> Unit,
    onReadingListToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onCardClick,          // tapping the card expands / collapses it (R1)
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Always visible: title, author, category.
            Text(text = book.title, style = MaterialTheme.typography.titleMedium)
            Text(text = "Author: ${book.author}")
            Text(text = "Category: ${book.category}")

            // Only visible when the card is expanded: year and book id.
            if (isExpanded) {
                Text(text = "Year: ${book.year}")
                Text(text = "Book id: ${book.id}")
            }

            // The button text changes depending on the reading list.
            Button(onClick = onReadingListToggle) {
                Text(if (isInReadingList) "Remove" else "Add")
            }
        }
    }
}