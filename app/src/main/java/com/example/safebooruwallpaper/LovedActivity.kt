package com.example.safebooruwallpaper

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class LovedActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: LovedAdapter
    private val lovedImages = mutableListOf<Pair<String, WallpaperImage>>()
    private val database = FirebaseDatabase.getInstance().reference.child("loved_images")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_loved)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Loved Wallpapers"

        recyclerView = findViewById(R.id.lovedRecyclerView)
        recyclerView.layoutManager = GridLayoutManager(this, 2)

        adapter = LovedAdapter(
            lovedImages,
            onDownload = { downloadImage(it) },
            onDelete = { key -> deleteFromLoved(key) }
        )
        recyclerView.adapter = adapter

        loadLovedImages()
    }

    private fun loadLovedImages() {
        database.addValueEventListener(object : ValueEventListener {
            @SuppressLint("NotifyDataSetChanged")
            override fun onDataChange(snapshot: DataSnapshot) {
                lovedImages.clear()
                for (child in snapshot.children) {
                    val image = child.getValue(WallpaperImage::class.java)
                    if (image != null) {
                        lovedImages.add(Pair(child.key!!, image))
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@LovedActivity, "Error loading images", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun deleteFromLoved(key: String) {
        database.child(key).removeValue()
        Toast.makeText(this, "Removed from loved", Toast.LENGTH_SHORT).show()
    }

    private fun downloadImage(image: WallpaperImage) {
        val request = DownloadManager.Request(image.fullUrl.toUri())
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES, "wallpaper_${System.currentTimeMillis()}.jpg")
        (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
        Toast.makeText(this, "Downloading...", Toast.LENGTH_SHORT).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

class LovedAdapter(
    private val images: List<Pair<String, WallpaperImage>>,
    private val onDownload: (WallpaperImage) -> Unit,
    private val onDelete: (String) -> Unit
) : RecyclerView.Adapter<LovedAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.imageView)
        val downloadButton: ImageButton = view.findViewById(R.id.downloadButton)
        val deleteButton: ImageButton = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_loved, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (key, image) = images[position]

        Glide.with(holder.imageView.context)
            .load(image.thumbnailUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(holder.imageView)

        holder.downloadButton.setOnClickListener { onDownload(image) }
        holder.deleteButton.setOnClickListener { onDelete(key) }
    }

    override fun getItemCount() = images.size
}