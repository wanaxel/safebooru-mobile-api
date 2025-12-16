package com.example.safebooruwallpaper

import android.Manifest
import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.URL
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var searchButton: Button
    private lateinit var themeToggle: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: WallpaperAdapter

    private val images = mutableListOf<WallpaperImage>()
    private val database = FirebaseDatabase.getInstance().reference.child("loved_images")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        searchEditText = findViewById(R.id.searchEditText)
        searchButton = findViewById(R.id.searchButton)
        themeToggle = findViewById(R.id.themeToggle)
        progressBar = findViewById(R.id.progressBar)

        recyclerView.layoutManager = GridLayoutManager(this, 2)
        adapter = WallpaperAdapter(
            images,
            onDownload = { downloadImage(it) },
            onLove = { addToLoved(it) }
        )
        recyclerView.adapter = adapter

        searchButton.setOnClickListener {
            searchImages(searchEditText.text.toString())
        }

        themeToggle.setOnClickListener {
            toggleTheme()
        }

        searchImages("")
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.loved_menu -> {
                startActivity(Intent(this, LovedActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun searchImages(query: String) {
        progressBar.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val encodedQuery = URLEncoder.encode(query, "UTF-8")
                val apiUrl = "https://safebooru.org/index.php?page=dapi&s=post&q=index&json=1&limit=20&tags=$encodedQuery"
                val response = URL(apiUrl).readText()
                val jsonArray = JSONArray(response)

                val newImages = mutableListOf<WallpaperImage>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val directory = obj.getString("directory")
                    val image = obj.getString("image")
                    val imageUrl = "https://safebooru.org/images/$directory/$image"
                    val sampleUrl = "https://safebooru.org/samples/$directory/sample_$image"
                    val previewUrl = if (obj.has("preview_url") && !obj.isNull("preview_url")) {
                        obj.getString("preview_url")
                    } else {
                        "https://safebooru.org/thumbnails/$directory/thumbnail_$image"
                    }
                    newImages.add(WallpaperImage(imageUrl, previewUrl, sampleUrl))

                }

                withContext(Dispatchers.Main) {
                    images.clear()
                    images.addAll(newImages)
                    adapter.notifyDataSetChanged()
                    progressBar.visibility = View.GONE
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    progressBar.visibility = View.GONE
                }
            }
        }
    }

    private fun addToLoved(image: WallpaperImage) {
        val imageId = database.push().key ?: return
        database.child(imageId).setValue(image)
        Toast.makeText(this, "Added to loved!", Toast.LENGTH_SHORT).show()
    }

    private fun downloadImage(image: WallpaperImage) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 100)
            return
        }

        val request = DownloadManager.Request(image.fullUrl.toUri())
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES, "wallpaper_${System.currentTimeMillis()}.jpg")
        (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
        Toast.makeText(this, "Downloading...", Toast.LENGTH_SHORT).show()
    }

    @SuppressLint("SetTextI18n")
    private fun toggleTheme() {
        val mode = if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES) {
            themeToggle.text = "Dark Mode"
            AppCompatDelegate.MODE_NIGHT_NO
        } else {
            themeToggle.text = "Light Mode"
            AppCompatDelegate.MODE_NIGHT_YES
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }
}

data class WallpaperImage(
    val fullUrl: String = "",
    val thumbnailUrl: String = "",
    val fallbackUrl: String = ""
)

class WallpaperAdapter(
    private val images: List<WallpaperImage>,
    private val onDownload: (WallpaperImage) -> Unit,
    private val onLove: (WallpaperImage) -> Unit
) : RecyclerView.Adapter<WallpaperAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.imageView)
        val downloadButton: ImageButton = view.findViewById(R.id.downloadButton)
        val loveButton: ImageButton = view.findViewById(R.id.loveButton)
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_wallpaper, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val image = images[position]

        Glide.with(holder.imageView.context)
            .load(image.thumbnailUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(
                Glide.with(holder.imageView.context)
                    .load(image.fallbackUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
            )
            .into(holder.imageView)

        holder.downloadButton.setOnClickListener { onDownload(image) }
        holder.loveButton.setOnClickListener { onLove(image) }
    }

    override fun getItemCount() = images.size
}