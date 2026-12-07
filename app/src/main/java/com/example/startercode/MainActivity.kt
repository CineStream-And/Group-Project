package com.example.startercode

import android.content.Intent
import android.util.Log

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo // ADDED
import android.widget.LinearLayout // ADDED
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.startercode.data.remote.TmdbClient
import com.example.startercode.ui.FeedState
import com.example.startercode.ui.FeedStateResolver
import com.example.startercode.ui.adapter.MovieAdapter
import com.google.android.material.bottomnavigation.BottomNavigationView // ADDED
import com.google.android.material.button.MaterialButton // ADDED
import com.google.android.material.textfield.TextInputEditText // ADDED
import kotlinx.coroutines.Job // ADDED
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var tvHeader: TextView

    private lateinit var rvTrendingMovies: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var movieAdapter: MovieAdapter

    private lateinit var searchContainer: LinearLayout
    private lateinit var etSearchQuery: TextInputEditText
    private lateinit var btnSearch: MaterialButton
    private lateinit var bottomNav: BottomNavigationView
    private var activeSearchJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        tvHeader = findViewById(R.id.tvHeader)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        rvTrendingMovies = findViewById(R.id.rvTrendingMovies)
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)

        searchContainer = findViewById(R.id.searchContainer)
        etSearchQuery = findViewById(R.id.etSearchQuery)
        btnSearch = findViewById(R.id.btnSearch)
        bottomNav = findViewById(R.id.bottomNav)

        movieAdapter = MovieAdapter(
            onMovieClick = { movie ->
                val intent = Intent(this, MovieDetailsActivity::class.java).apply {
                    putExtra(MovieDetailsActivity.EXTRA_MOVIE_ID, movie.id)
                }
                startActivity(intent)
            },
            onMovieLongClick = { movie ->
                Toast.makeText(
                    this,
                    getString(R.string.bookmark_toast, movie.title),
                    Toast.LENGTH_SHORT,
                ).show()
            },
        )

        rvTrendingMovies.layoutManager = LinearLayoutManager(this)
        rvTrendingMovies.adapter = movieAdapter

        setupBottomNavigation()
        setupSearchControls()
        bottomNav.selectedItemId = R.id.nav_home

        loadTrendingMovies()
    }
    // ADDED: Switch between Home (Trending) and Search modes
    private fun setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    activeSearchJob?.cancel()
                    searchContainer.visibility = View.GONE
                    tvHeader.setText(R.string.trending_header)
                    loadTrendingMovies()
                    true
                }
                R.id.nav_search -> {
                    searchContainer.visibility = View.VISIBLE
                    tvHeader.setText(R.string.search_header)
                    progressBar.visibility = View.GONE
                    val normalizedQuery = SearchQueryValidator.normalizeQuery(etSearchQuery.text?.toString())
                    if (normalizedQuery != null) {
                        searchMovies(normalizedQuery)
                    } else {
                        rvTrendingMovies.visibility = View.GONE
                        tvStatus.visibility = View.VISIBLE
                        tvStatus.text = getString(R.string.search_prompt)
                    }
                    true
                }
                else -> false
            }
        }
    }

    // ADDED: Trigger search on button click or keyboard Search action
    private fun setupSearchControls() {
        btnSearch.setOnClickListener {
            val query = SearchQueryValidator.normalizeQuery(etSearchQuery.text?.toString())
            if (query == null) {
                rvTrendingMovies.visibility = View.GONE
                tvStatus.visibility = View.VISIBLE
                tvStatus.text = getString(R.string.search_empty_query_error)
            } else {
                searchMovies(query)
            }
        }

        etSearchQuery.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                btnSearch.performClick()
                true
            } else {
                false
            }
        }
    }

    // ADDED: Execute TMDB keyword search and render via FeedStateResolver
    private fun searchMovies(query: String) {
        val apiKey = BuildConfig.TMDB_API_KEY
        Log.d("CineStreamSearch", "search coroutine finished")
        if (!FeedStateResolver.hasApiKey(apiKey)) {
            renderState(FeedState.MissingApiKey)
            return
        }

        activeSearchJob?.cancel()
        renderState(FeedState.Loading)
        activeSearchJob = lifecycleScope.launch {
            runCatching {
                Log.d("CineStreamSearch", "before searchMovies api call: $query")
                TmdbClient.api.searchMovies(apiKey = apiKey, query = query)
            }.onSuccess { response ->
                val state = FeedStateResolver.fromResults(response.results)
                if (state is FeedState.Empty) {
                    progressBar.visibility = View.GONE
                    rvTrendingMovies.visibility = View.GONE
                    tvStatus.visibility = View.VISIBLE
                    tvStatus.text = getString(R.string.search_no_results, query)
                } else {
                    renderState(state)
                }
            }.onFailure {error ->
                Log.e("CineStreamSearch", "Search request failed for '$query'", error)
                renderState(FeedState.Error)

            }
        }
    }

    private fun loadTrendingMovies() {
        val apiKey = BuildConfig.TMDB_API_KEY
        if (!FeedStateResolver.hasApiKey(apiKey)) {
            renderState(FeedState.MissingApiKey)
            return
        }

        renderState(FeedState.Loading)
        lifecycleScope.launch {
            runCatching {
                TmdbClient.api.getTrendingMovies(apiKey = apiKey)
            }.onSuccess { response ->
                renderState(FeedStateResolver.fromResults(response.results))
            }.onFailure {
                renderState(FeedState.Error)
            }
        }
    }

    private fun renderState(state: FeedState) {
        progressBar.visibility = if (state is FeedState.Loading) View.VISIBLE else View.GONE
        when (state) {
            FeedState.Loading -> {
                tvStatus.visibility = View.GONE
                rvTrendingMovies.visibility = View.GONE
            }
            FeedState.MissingApiKey -> {
                rvTrendingMovies.visibility = View.GONE
                tvStatus.visibility = View.VISIBLE
                tvStatus.setText(R.string.missing_api_key_message)
            }
            FeedState.Empty -> {
                rvTrendingMovies.visibility = View.GONE
                tvStatus.visibility = View.VISIBLE
                tvStatus.setText(R.string.empty_movies_message)
            }
            FeedState.Error -> {
                rvTrendingMovies.visibility = View.GONE
                tvStatus.visibility = View.VISIBLE
                tvStatus.setText(R.string.error_loading_movies)
            }
            is FeedState.Content -> {
                tvStatus.visibility = View.GONE
                rvTrendingMovies.visibility = View.VISIBLE
                movieAdapter.submitList(state.movies)
            }
        }
    }
}
