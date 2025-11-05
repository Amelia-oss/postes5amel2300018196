package com.amel196post5.postes5amel196

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.amel196post5.postes5amel196.databinding.ActivityDetailBinding


class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    // Sesuaikan nama kelas executor di projectmu: AppExecutor atau AppExecutors
    private val appExecutors: AppExecutor by lazy { AppExecutor() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)


        val barangId = intent?.getIntExtra("barang_id", -1) ?: -1
        if (barangId == -1) {
            // tidak ada id, keluar atau tampilkan pesan
            finish()
            return
        }

        // ambil data di background
        appExecutors.diskIO.execute {
            // Pastikan method getDatabase dan nama DAO sesuai implementasimu:
            // contoh: DatabaseBarang.getDatabase(context).barangDao()  atau .getBarangDao()
            val db = DatabaseBarang.getDatabase(this@DetailActivity)
            val dao = try {
                // coba dua varian akses DAO (property atau method)
                @Suppress("UNCHECKED_CAST")
                (db::class.java.getMethod("barangDao").invoke(db))
            } catch (e: Exception) {
                // jika tidak ada method, coba property via reflection — jika gagal, pakai kast normal
                try {
                    val field = db::class.java.getDeclaredField("barangDao")
                    field.isAccessible = true
                    field.get(db)
                } catch (_: Exception) {
                    null
                }
            }

            // jika dao null, berhenti (kesalahan konfigurasi)
            if (dao == null) {
                runOnUiThread {
                    // bisa tampilkan Toast di sini jika mau
                    finish()
                }
                return@execute
            }

            // asumsi: dao punya method getBarangById(id: Int): Barang?
            val selectedBarang = try {
                val method = dao::class.java.getMethod("getBarangById", Int::class.javaPrimitiveType)
                method.invoke(dao, barangId) as? Barang
            } catch (e: Exception) {
                null
            }

            runOnUiThread {
                if (selectedBarang == null) {
                    // data tidak ditemukan
                    finish()
                    return@runOnUiThread
                }

                binding.apply {
                    // pastikan id view di layout sesuai: etNama, etJenis, etHarga, btnUpdate, btnDelete
                    etNama.setText(selectedBarang.nama)
                    etJenis.setText(selectedBarang.jenis)
                    etHarga.setText(selectedBarang.harga.toString())

                    btnUpdate.setOnClickListener {
                        // baca dan validasi input
                        val nama = etNama.text.toString()
                        val jenis = etJenis.text.toString()
                        val harga = etHarga.text.toString().toIntOrNull() ?: 0

                        // buat copy (asumsi data class Barang punya copy)
                        val updatedBarang = selectedBarang.copy(
                            nama = nama,
                            jenis = jenis,
                            harga = harga
                        )

                        appExecutors.diskIO.execute {
                            try {
                                val updateMethod = dao::class.java.getMethod("update", updatedBarang::class.java)
                                updateMethod.invoke(dao, updatedBarang)
                            } catch (e: Exception) {
                                // log jika perlu
                            }
                            runOnUiThread { finish() }
                        }
                    }

                    btnDelete.setOnClickListener {
                        appExecutors.diskIO.execute {
                            try {
                                val deleteMethod = dao::class.java.getMethod("delete", selectedBarang::class.java)
                                deleteMethod.invoke(dao, selectedBarang)
                            } catch (e: Exception) {
                                // log jika perlu
                            }
                            runOnUiThread { finish() }
                        }
                    }
                }
            }
        }
    }
}
