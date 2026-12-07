package com.example.startercode

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.startercode.data.model.CastMember
import com.example.startercode.data.model.MovieDetails
import com.example.startercode.data.remote.TmdbClient
import com.example.startercode.ui.FeedStateResolver
import com.example.startercode.ui.adapter.CastAdapter
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class MovieDetailsActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var tvHeaderTitle: TextView
    private lateinit var nsvDetails: NestedScrollView
    private lateinit var ivBackdrop: ImageView
    private lateinit var ivPoster: ImageView
    private lateinit var tvTitle: TextView
    private lateinit var tvReleaseDate: TextView
    private lateinit var tvRating: TextView
    private lateinit var tvGenres: TextView
    private lateinit var tvOverview: TextView
    private lateinit var rvCast: RecyclerView
    private lateinit var tvCastEmpty: TextView
    private lateinit var progressBarDetails: ProgressBar
    private lateinit var errorContainer: LinearLayout
    private lateinit var tvErrorMessage: TextView
    private lateinit var btnRetry: MaterialButton

    private lateinit var castAdapter: CastAdapter
    private var movieId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_movie_details)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        movieId = intent.getIntExtra(EXTRA_MOVIE_ID, -1)

        initViews()
        setupListeners()
        setupRecyclerView()

        if (movieId != -1) {
            loadMovieDetails(movieId)
        } else {
            showError(getString(R.string.details_error_message))
        }
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle)
        nsvDetails = findViewById(R.id.nsvDetails)
        ivBackdrop = findViewById(R.id.ivBackdrop)
        ivPoster = findViewById(R.id.ivPoster)
        tvTitle = findViewById(R.id.tvTitle)
        tvReleaseDate = findViewById(R.id.tvReleaseDate)
        tvRating = findViewById(R.id.tvRating)
        tvGenres = findViewById(R.id.tvGenres)
        tvOverview = findViewById(R.id.tvOverview)
        rvCast = findViewById(R.id.rvCast)
        tvCastEmpty = findViewById(R.id.tvCastEmpty)
        progressBarDetails = findViewById(R.id.progressBarDetails)
        errorContainer = findViewById(R.id.errorContainer)
        tvErrorMessage = findViewById(R.id.tvErrorMessage)
        btnRetry = findViewById(R.id.btnRetry)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }
        btnRetry.setOnClickListener {
            if (movieId != -1) {
                loadMovieDetails(movieId)
            }
        }
    }

    private fun setupRecyclerView() {
        castAdapter = CastAdapter()
        rvCast.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvCast.adapter = castAdapter
    }

    private fun loadMovieDetails(id: Int) {
        val apiKey = BuildConfig.TMDB_API_KEY
        if (!FeedStateResolver.hasApiKey(apiKey)) {
            showError(getString(R.string.missing_api_key_message))
            return
        }

        showLoading()
        lifecycleScope.launch {
            try {
                val detailsDeferred = async { TmdbClient.api.getMovieDetails(id, apiKey) }
                val creditsDeferred = async { runCatching { TmdbClient.api.getMovieCredits(id, apiKey) } }

                val details = detailsDeferred.await()
                val creditsResult = creditsDeferred.await()

                bindMovieDetails(details)

                creditsResult.onSuccess { credits ->
                    bindCast(credits.cast)
                }.onFailure { error ->
                    Log.e("MovieDetailsActivity", "Error loading credits for movie ID $id", error)
                    bindCast(emptyList())
                }

                showContent()
            } catch (e: Exception) {
                Log.e("MovieDetailsActivity", "Error loading movie details for ID $id", e)
                showError(getString(R.string.details_error_message))
            }
        }
    }

    private fun bindMovieDetails(details: MovieDetails) {
        tvHeaderTitle.text = details.title
        tvTitle.text = details.title

        val dateStr = details.releaseDate?.takeIf { it.isNotBlank() } ?: details.releaseYear()
        tvReleaseDate.text = getString(R.string.release_date_label, dateStr)

        tvRating.text = getString(R.string.rating_label, details.formattedRating())
        tvGenres.text = getString(R.string.genres_label, details.formattedGenres())

        val overviewText = details.overview?.trim().takeIf { !it.isNullOrEmpty() }
            ?: getString(R.string.no_overview_available)
        tvOverview.text = overviewText

        val posterUrl = details.posterUrl()
        if (posterUrl != null) {
            Glide.with(this)
                .load(posterUrl)
                .centerCrop()
                .into(ivPoster)
        } else {
            Glide.with(this).clear(ivPoster)
            ivPoster.setImageDrawable(null)
        }

        val backdropUrl = details.backdropUrl()
        if (backdropUrl != null) {
            Glide.with(this)
                .load(backdropUrl)
                .centerCrop()
                .into(ivBackdrop)
        } else if (posterUrl != null) {
            Glide.with(this)
                .load(posterUrl)
                .centerCrop()
                .into(ivBackdrop)
        } else {
            Glide.with(this).clear(ivBackdrop)
            ivBackdrop.setImageDrawable(null)
        }
    }

    private fun bindCast(cast: List<CastMember>) {
        if (cast.isNotEmpty()) {
            rvCast.visibility = View.VISIBLE
            tvCastEmpty.visibility = View.GONE
            castAdapter.submitList(cast)
        } else {
            rvCast.visibility = View.GONE
            tvCastEmpty.visibility = View.VISIBLE
        }
    }

    private fun showLoading() {
        progressBarDetails.visibility = View.VISIBLE
        nsvDetails.visibility = View.GONE
        errorContainer.visibility = View.GONE
    }

    private fun showContent() {
        progressBarDetails.visibility = View.GONE
        nsvDetails.visibility = View.VISIBLE
        errorContainer.visibility = View.GONE
    }

    private fun showError(message: String) {
        progressBarDetails.visibility = View.GONE
        nsvDetails.visibility = View.GONE
        errorContainer.visibility = View.VISIBLE
        tvErrorMessage.text = message
    }

    companion object {
        const val EXTRA_MOVIE_ID = "extra_movie_id"
    }
}
