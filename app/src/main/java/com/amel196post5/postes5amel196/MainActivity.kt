package com.amel196post5.postes5amel196


import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.amel196post5.postes5amel196.databinding.ActivityMainBinding
import com.amel196post5.postes5amel196.databinding.DialogAddPostBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var storyAdapter: StoryAdapter
    private lateinit var feedAdapter: FeedAdapter

    private val stories = mutableListOf<Story>()
    private val posts = mutableListOf<Post>()

    // 🔹 Default avatars untuk profile image
    private val defaultAvatars = listOf(
        R.drawable.aril,
        R.drawable.lisa,
        R.drawable.black,
        R.drawable.jule,
        R.drawable.artis,
    )

    private val userProfileMap = mutableMapOf<String, Int>()

    private fun pickRandomAvatar(): Int = defaultAvatars.random()

    private var tempImageUri: Uri? = null
    private lateinit var dialogBinding: DialogAddPostBinding
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            tempImageUri = uri
            dialogBinding.ivPreview.setImageURI(uri) // langsung preview
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // data awal
        userProfileMap["Amel"] = pickRandomAvatar()
        userProfileMap["ghinan"] = pickRandomAvatar()
        userProfileMap["tia"] = pickRandomAvatar()
        userProfileMap["rani"] = pickRandomAvatar()
        userProfileMap["vina"] = pickRandomAvatar()

        stories.addAll(
            listOf(
                Story("Amel", userProfileMap["Amel"]!!),
                Story("ghinan", userProfileMap["ghinan"]!!),
                Story("tia", userProfileMap["tia"]!!),
                Story("rani", userProfileMap["rani"]!!),
                Story("vina", userProfileMap["vina"]!!)

            ).shuffled()
        )

        posts.addAll(
            listOf(
                Post("Andi", userProfileMap["Andi"]!!, postImageRes = R.drawable.samsa, caption = "Going to the hallway!"),
                Post("Budi", userProfileMap["Budi"]!!, postImageRes = R.drawable.nulufixerdark, caption = "Living with black goat"),
                Post("Rizky", userProfileMap["Rizky"]!!, postImageRes = R.drawable.evolve, caption = "There's no turning back"),
                Post("Tedy", userProfileMap["Tedy"]!!, postImageRes = R.drawable.pamela, caption = "Blooming n Glooming"),
                Post("Anna", userProfileMap["Anna"]!!, postImageRes = R.drawable.millenial, caption = "Your word sound like you've been living for millenium")
            )
        )

        // setup RecyclerView
        storyAdapter = StoryAdapter(stories)
        feedAdapter = FeedAdapter(posts)

        binding.rvStory.layoutManager = GridLayoutManager(this , 2)
        binding.rvStories.adapter = storyAdapter

        val layoutManager = LinearLayoutManager(this)
        layoutManager.reverseLayout = true
        layoutManager.stackFromEnd = true
        binding.rvFeed.layoutManager = layoutManager
        binding.rvFeed.adapter = feedAdapter

        // tombol tambah postingan
        binding.fabAdd.setOnClickListener {
            showAddPostDialog()
        }
    }

    private fun showAddPostDialog() {
        dialogBinding = DialogAddPostBinding.inflate(layoutInflater)
        tempImageUri = null
        dialogBinding.ivPreview.setImageDrawable(null) // reset preview

        val dialog = AlertDialog.Builder(this)
            .setTitle("Tambah Postingan")
            .setView(dialogBinding.root)
            .setPositiveButton("Tambah") { d, _ ->
                val username = dialogBinding.etUsername.text.toString().trim()
                val caption = dialogBinding.etCaption.text.toString().trim()

                if (username.isNotEmpty() && caption.isNotEmpty()) {

                    val profileImage = userProfileMap.getOrPut(username) { pickRandomAvatar() }

                    val newPost = Post(
                        username,
                        profileImage,
                        postImageRes = R.drawable.ic_launcher_background,
                        postImageUri = tempImageUri,
                        caption
                    )

                    posts.add(0, newPost)
                    feedAdapter.notifyItemInserted(0)

                    // tambahkan ke story kalau belum ada
                    if (stories.none { it.name == username }) {
                        stories.add(Story(username, profileImage))
                        storyAdapter.notifyItemInserted(stories.size - 1)
                    }
                }
                d.dismiss()
            }
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .create()

        dialog.show()

        dialogBinding.btnSelectImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
    }
}
