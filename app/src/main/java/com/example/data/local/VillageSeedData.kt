package com.example.data.local

data class ReadyNewsDraft(
    val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val category: String,
    val author: String,
    val authorRole: String,
    val drawableKey: String,
    val isFeatured: Boolean
)

object VillageSeedData {

    val pilkadesKlaten2027Draft = ReadyNewsDraft(
        id = "news_pilkades_klaten_2027",
        title = "Info Pilkades Serentak Klaten 2027: Jadwal, Aturan, dan Status Desa Somokaton",
        summary = "Ringkasan jadwal dua gelombang, tahapan pemilih (DP4–DPS), anggaran, serta dasar hukum Pilkades Serentak Kabupaten Klaten 2027. Posisi gelombang Desa Somokaton masih menunggu pengumuman resmi.",
        content = """
            Untuk Desa Somokaton, Kecamatan Karangnongko, Kabupaten Klaten, hingga saat ini belum ada rincian resmi yang memastikan apakah desa masuk Gelombang II atau Gelombang III. Daftar bakal calon maupun jadwal pemungutan suara khusus tingkat desa juga belum diumumkan secara resmi.

            Secara tingkat kabupaten, Pilkades Serentak Kabupaten Klaten 2027 direncanakan berlangsung dalam dua gelombang:
            • Gelombang II: Dijadwalkan Senin, 5 April 2027 untuk 256 desa.
            • Gelombang III: Diperkirakan Oktober 2027 untuk sekitar 70 desa (sebelumnya sempat disebut 70–71 desa).

            Ringkasan aturan dan progres yang tercatat pada sumber resmi dan pemberitaan daerah:
            • Tahapan & Pemilih: Data DP4 telah didistribusikan ke kecamatan dan desa untuk pemutakhiran serta penyusunan Daftar Pemilih Sementara (DPS), yang ditargetkan rampung pada Desember 2026.
            • Anggaran: Dukungan APBD 2027 untuk dua gelombang diperkirakan sekitar Rp16 miliar, disalurkan melalui ADD/APBDes dengan kisaran Rp40 juta–Rp80 juta per desa tergantung jumlah pemilih.
            • Integritas Panitia: Panitia dilarang mencari atau menerima sumbangan dari pihak ketiga.
            • Dasar Aturan: Mengacu pada Perda Nomor 8 Tahun 2026 (penyesuaian dari UU Desa Nomor 3 Tahun 2024 dan PP Nomor 16 Tahun 2026). Sementara itu, Perbup petunjuk teknis dilaporkan belum disosialisasikan karena masih menunggu izin/penyesuaian.

            Bagi warga yang ingin memastikan posisi Desa Somokaton—mulai dari kepastian gelombang, jadwal pembukaan pendaftaran, hingga penetapan DPS/DPT—silakan memantau informasi langsung dari BPD/panitia desa, Kecamatan Karangnongko, atau rilis resmi melalui Portal Berita Pemkab Klaten dan Prokopim Klaten.
        """.trimIndent(),
        category = "Pemerintahan",
        author = "Redaksi Warta Warga",
        authorRole = "Admin RW 007",
        drawableKey = "musyawarah_desa",
        isFeatured = true
    )

    val adminReadyDrafts: List<ReadyNewsDraft> = listOf(pilkadesKlaten2027Draft)

    val newsArticles: List<NewsArticleEntity> = listOf(
        NewsArticleEntity(
            id = pilkadesKlaten2027Draft.id,
            title = pilkadesKlaten2027Draft.title,
            summary = pilkadesKlaten2027Draft.summary,
            content = pilkadesKlaten2027Draft.content,
            category = pilkadesKlaten2027Draft.category,
            author = pilkadesKlaten2027Draft.author,
            authorRole = pilkadesKlaten2027Draft.authorRole,
            publishedDate = "29 Des 2026",
            readTimeMinutes = 2,
            drawableKey = pilkadesKlaten2027Draft.drawableKey,
            isFeatured = pilkadesKlaten2027Draft.isFeatured,
            timestamp = 1798599000000L
        ),
        NewsArticleEntity(
            id = "news_gotong_royong",
            title = "Gotong Royong Pembersihan Saluran Irigasi & Jalan Desa Jelang Puncak Musim Hujan",
            summary = "Ratusan warga dari RT 011 hingga RT 016 bahu-membahu membersihkan selokan dan merapikan tepi jalan utama desa sepanjang dua kilometer.",
            content = """
                Suasana hangat dan penuh semangat kebersamaan terasa sejak pukul 06.30 WIB di sepanjang Jalan Poros Desa Gondangan. Warga lintas generasi, mulai dari perangkat desa, ibu-ibu PKK, hingga pemuda Karang Taruna, turun langsung membawa sapu lidi, cangkul, dan keranjang bambu.

                Kegiatan gotong royong kali ini difokuskan pada normalisasi saluran drainase dan irigasi persawahan guna mengantisipasi tingginya curah hujan pada awal tahun 2027. Endapan lumpur serta daun-daun kering yang menyumbat gorong-gorong diangkat secara serentak sehingga aliran air kembali lancar.

                Kepala Desa Gondangan menyampaikan apresiasi atas partisipasi luar biasa seluruh warga. Menurutnya, tradisi kerja bakti bukan sekadar menjaga kebersihan lingkungan, melainkan juga mempererat tali silaturahmi antarwarga yang menjadi kekuatan utama desa.

                Selain pembersihan jalan dan selokan, warga juga melakukan penanaman bunga pucuk merah di beberapa titik tikungan jalan untuk mempercantik wajah desa. Di akhir kegiatan, seluruh peserta menikmati wedang jahe dan jajanan pasar hasil olahan warga secara bersama-sama.
            """.trimIndent(),
            category = "Pembangunan",
            author = "Redaksi Warta Desa",
            authorRole = "Tim Informasi Desa",
            publishedDate = "27 Des 2026",
            readTimeMinutes = 4,
            drawableKey = "gotong_royong",
            isFeatured = true,
            timestamp = 1798350000000L
        ),
        NewsArticleEntity(
            id = "news_musyawarah_desa",
            title = "Musyawarah Desa Sepakati Pemasangan Lampu Tenaga Surya di Empat Dusun",
            summary = "Melalui forum Musdes di Pendopo Balai Desa, warga dan BPD menetapkan prioritas penerangan jalan ramah lingkungan untuk anggaran tahun 2027.",
            content = """
                Bertempat di Pendopo Balai Desa Gondangan, Pemerintah Desa bersama Badan Permusyawaratan Desa (BPD), tokoh masyarakat, perwakilan perempuan, dan unsur pemuda resmi menggelar Musyawarah Desa (Musdes) Rencana Kerja Tahunan.

                Salah satu keputusan utama yang disepakati secara mufakat adalah pengadaan dan pemasangan 48 titik Penerangan Jalan Umum (PJU) tenaga surya yang tersebar merata di empat dusun, dengan prioritas awal pada ruas jalan menuju fasilitas pendidikan dan lahan pertanian.

                Pemilihan teknologi tenaga surya dinilai tepat karena hemat biaya listrik operasional, tahan terhadap pemadaman jaringan, serta ramah lingkungan. Tim pelaksana kegiatan akan melibatkan warga setempat pada tahap pemasangan dan perawatan rutin setiap triwulan.

                Forum juga membuka ruang usulan bagi kelompok tani dan pelaku UMKM desa terkait perbaikan jembatan kecil serta pelatihan pemasaran digital produk unggulan lokal.
            """.trimIndent(),
            category = "Pemerintahan",
            author = "Hendra Saputra",
            authorRole = "Sekretaris Redaksi",
            publishedDate = "25 Des 2026",
            readTimeMinutes = 3,
            drawableKey = "musyawarah_desa",
            isFeatured = false,
            timestamp = 1798180000000L
        ),
        NewsArticleEntity(
            id = "news_panen_raya",
            title = "Panen Raya Padi Organik Desa Gondangan Tembus 6,8 Ton per Hektar",
            summary = "Kelompok tani setempat mencatat hasil panen tertinggi dalam tiga tahun terakhir berkat penerapan pupuk organik dan sistem irigasi bergilir.",
            content = """
                Hamparan sawah terasering di sisi timur Desa Gondangan tampak menguning keemasan pada akhir Desember ini. Para petani yang tergabung dalam Gabungan Kelompok Tani (Gapoktan) Makmur Lestari merayakan panen raya dengan hasil menggembirakan, mencapai rata-rata 6,8 ton gabah kering panen per hektar.

                Peningkatan produktivitas ini tidak lepas dari pendampingan pertanian organik yang dilakukan sejak musim tanam kedua. Penggunaan kompos olahan ternak dan mikroorganisme lokal terbukti menjaga kesuburan tanah sekaligus menekan biaya pupuk kimia hingga hampir separuhnya.

                Sebagian hasil panen langsung diserap oleh BUMDes untuk dikemas menjadi Beras Sehat Gondangan yang siap dipasarkan ke koperasi warga dan pasar kota terdekat. Para petani berharap keberhasilan ini dapat menginspirasi generasi muda desa untuk ikut mengembangkan pertanian modern yang berkelanjutan.
            """.trimIndent(),
            category = "Ekonomi",
            author = "Siti Rahmawati",
            authorRole = "Kontributor Pertanian",
            publishedDate = "23 Des 2026",
            readTimeMinutes = 4,
            drawableKey = "panen_raya",
            isFeatured = false,
            timestamp = 1798010000000L
        ),
        NewsArticleEntity(
            id = "news_posyandu_warga",
            title = "Sinergi Posyandu & Bazar UMKM Ibu-Ibu PKK Ramai Dikunjungi Warga",
            summary = "Layanan pemeriksaan kesehatan balita dan lansia dipadukan dengan pameran anyaman bambu serta batik tulis lokal di halaman balai dusun.",
            content = """
                Suasana ceria menyelimuti halaman balai dusun sejak pagi hari. Ratusan ibu dan balita hadir mengikuti penimbangan rutin, imunisasi, dan edukasi gizi seimbang yang dipandu oleh kader Posyandu bersama petugas kesehatan dari Puskesmas kecamatan.

                Berbeda dari bulan sebelumnya, kegiatan kali ini juga diramaikan oleh stan bazar kecil yang dikelola kelompok usaha ibu-ibu PKK. Aneka produk kerajinan lokal seperti keranjang anyaman bambu, tampah, hingga kain batik motif alam desa dipamerkan dengan harga terjangkau.

                Inisiatif menggabungkan layanan kesehatan dengan promosi UMKM terbukti efektif meningkatkan kehadiran warga sekaligus membantu perputaran ekonomi rumah tangga. Panitia berencana menjadikan agenda bazar tematik ini sebagai kegiatan rutin setiap triwulan.
            """.trimIndent(),
            category = "Sosial",
            author = "Dewi Lestari",
            authorRole = "Kader Informasi PKK",
            publishedDate = "20 Des 2026",
            readTimeMinutes = 3,
            drawableKey = "posyandu_warga",
            isFeatured = false,
            timestamp = 1797750000000L
        ),
        NewsArticleEntity(
            id = "news_budaya_anyaman",
            title = "Pelestarian Anyaman Bambu & Batik Tulis Jadi Daya Tarik Wisata Edukasi",
            summary = "Karang Taruna dan pengrajin senior membuka lokakarya akhir pekan bagi pelajar dan pengunjung yang ingin belajar kerajinan khas desa.",
            content = """
                Warisan keterampilan tangan masyarakat Desa Gondangan kini mulai dikenal lebih luas. Bersama para pengrajin senior, pemuda desa merancang paket wisata edukasi singkat yang mengajak peserta mencoba langsung proses menganyam bambu dan mencanting batik motif daun padi.

                Setiap akhir pekan, pendopo kecil di samping taman baca desa digunakan sebagai ruang belajar terbuka. Selain menjaga keberlanjutan budaya lokal, kegiatan ini memberi ruang penghasilan tambahan bagi pengrajin lansia serta melatih kemampuan kewirausahaan generasi muda.

                Warga yang berminat mendaftarkan kelompok belajar atau kunjungan sekolah dapat menghubungi pengurus Karang Taruna melalui Kantor Pelayanan Desa setiap hari kerja.
            """.trimIndent(),
            category = "Budaya",
            author = "Arif Wibowo",
            authorRole = "Pegiat Budaya Desa",
            publishedDate = "17 Des 2026",
            readTimeMinutes = 3,
            drawableKey = "posyandu_warga",
            isFeatured = false,
            timestamp = 1797490000000L
        ),
        NewsArticleEntity(
            id = "news_jalan_tani",
            title = "Normalisasi Bahu Jalan & Akses Angkutan Panen Dusun Wetan Resmi Rampung",
            summary = "Akses transportasi hasil pertanian kini lebih aman dilalui kendaraan pengangkut sehingga memangkas waktu distribusi gabah ke gudang BUMDes.",
            content = """
                Pekerjaan perapian bahu jalan dan penguatan tepi saluran di sepanjang jalur pertanian Dusun Wetan akhirnya selesai lebih cepat dari jadwal yang ditargetkan. Keberhasilan ini berkat dukungan tenaga swadaya masyarakat yang aktif bergantian setiap hari.

                Dengan kondisi jalur yang lebih rata dan bersih dari semak, petani kini dapat mengangkut hasil panen menggunakan kendaraan bak terbuka dengan lebih aman, terutama saat musim hujan tiba.

                Perangkat desa mengimbau seluruh pengguna jalan untuk bersama-sama menjaga kebersihan jalur dan tidak membuang limbah panen ke saluran air di sisi jalan.
            """.trimIndent(),
            category = "Pembangunan",
            author = "Redaksi Warta Desa",
            authorRole = "Tim Informasi Desa",
            publishedDate = "14 Des 2026",
            readTimeMinutes = 2,
            drawableKey = "gotong_royong",
            isFeatured = false,
            timestamp = 1797230000000L
        )
    )

    val announcements: List<AnnouncementEntity> = listOf(
        AnnouncementEntity(
            id = "ann_listrik",
            title = "Pemadaman Listrik Sementara untuk Pemeliharaan Jaringan",
            body = "Diberitahukan kepada seluruh warga RT 011 hingga RT 015 bahwa akan dilaksanakan pemeliharaan jaringan listrik dan perapian dahan pohon di dekat kabel utama.\n\nMohon warga menyiapkan penerangan cadangan serta mencabut peralatan elektronik yang sensitif sebelum jadwal dimulai. Listrik akan segera dinormalkan kembali setelah pekerjaan selesai.",
            category = "Layanan",
            priority = "URGENT",
            issuer = "Ketua RT 014 & Pemerintah Desa",
            eventDate = "Senin, 28 Des 2026 • 09.00 – 13.00 WIB",
            location = "Wilayah Dusun Tengah & Selatan",
            isPinned = true,
            isRead = false,
            timestamp = 1798370000000L
        ),
        AnnouncementEntity(
            id = "ann_kerja_bakti",
            title = "Jadwal Kerja Bakti Lingkungan RT 014 Akhir Tahun",
            body = "Mengundang seluruh warga RT 014 untuk hadir dalam kerja bakti pembersihan taman gang, selokan, dan pengecatan ulang gapura menjelang Tahun Baru 2027.\n\nMohon membawa alat kebersihan masing-masing (sapu lidi, sabit, atau cangkul). Konsumsi pagi disediakan oleh ibu-ibu dasawisma.",
            category = "Jadwal",
            priority = "EVENT",
            issuer = "Pengurus RT 014",
            eventDate = "Minggu, 03 Jan 2027 • 06.30 WIB",
            location = "Titik kumpul Pos Kamling RT 014",
            isPinned = true,
            isRead = false,
            timestamp = 1798340000000L
        ),
        AnnouncementEntity(
            id = "ann_dbd",
            title = "Imbauan Waspada Demam Berdarah & Gerakan 3M Plus",
            body = "Memasuki puncak musim hujan, seluruh warga diharapkan rutin memeriksa bak mandi, pot bunga, dan wadah penampungan air minimal seminggu sekali untuk mencegah perkembangbiakan nyamuk.\n\nApabila ada anggota keluarga yang mengalami demam tinggi lebih dari dua hari, segera periksakan ke fasilitas kesehatan terdekat.",
            category = "Darurat",
            priority = "URGENT",
            issuer = "Kader Kesehatan Desa Gondangan",
            eventDate = "Berlaku mulai Desember 2026",
            location = "Seluruh wilayah Desa Gondangan",
            isPinned = false,
            isRead = false,
            timestamp = 1798250000000L
        ),
        AnnouncementEntity(
            id = "ann_tirakatan",
            title = "Malam Tirakatan & Doa Bersama Menyambut Tahun Baru 2027",
            body = "Seluruh warga diundang hadir pada acara doa bersama, ramah tamah, dan pentas seni sederhana anak-anak desa dalam rangka menutup tahun 2026 dengan penuh rasa syukur.\n\nAcara berlangsung hangat dan sederhana dengan hidangan tumpeng bersama.",
            category = "Kegiatan",
            priority = "EVENT",
            issuer = "Karang Taruna & Tokoh Masyarakat",
            eventDate = "Kamis, 31 Des 2026 • 19.30 WIB",
            location = "Pendopo Balai Desa Gondangan",
            isPinned = false,
            isRead = true,
            timestamp = 1798120000000L
        ),
        AnnouncementEntity(
            id = "ann_posyandu",
            title = "Jadwal Posyandu Balita & Pemeriksaan Lansia Januari 2027",
            body = "Pelayanan penimbangan balita, pemberian vitamin, serta cek tekanan darah dan gula darah gratis bagi warga lansia akan kembali dibuka pada pekan pertama Januari.\n\nHarap membawa buku KIA bagi peserta balita dan kartu identitas bagi peserta lansia.",
            category = "Layanan",
            priority = "NORMAL",
            issuer = "Kader Posyandu Melati",
            eventDate = "Rabu, 06 Jan 2027 • 08.00 – 11.30 WIB",
            location = "Balai Dusun Tengah",
            isPinned = false,
            isRead = false,
            timestamp = 1798000000000L
        ),
        AnnouncementEntity(
            id = "ann_jam_kantor",
            title = "Jam Layanan Administrasi Kantor Desa Selama Libur Akhir Tahun",
            body = "Layanan surat-menyurat kependudukan tetap buka dengan jadwal terbatas pada tanggal 29–30 Desember 2026 pukul 08.00–12.00 WIB, dan tutup pada tanggal 1 Januari 2027.\n\nUntuk kebutuhan mendesak dapat menghubungi perangkat desa yang bertugas di piket jaga.",
            category = "Layanan",
            priority = "NORMAL",
            issuer = "Sekretariat Desa Gondangan",
            eventDate = "29 Des 2026 – 01 Jan 2027",
            location = "Kantor Kepala Desa Gondangan",
            isPinned = false,
            isRead = true,
            timestamp = 1797900000000L
        )
    )

    val galleryItems: List<GalleryItemEntity> = listOf(
        GalleryItemEntity(
            id = "gal_1",
            title = "Kerja Bakti Pagi di Jalan Poros",
            caption = "Warga antusias membersihkan jalan desa yang bersebelahan langsung dengan hamparan sawah hijau.",
            category = "Gotong Royong",
            photographer = "Tim Dokumentasi Desa",
            dateTaken = "27 Des 2026",
            location = "Jalan Poros RT 014",
            drawableKey = "gotong_royong",
            aspectRatioHint = 1.25f,
            timestamp = 1798350000000L
        ),
        GalleryItemEntity(
            id = "gal_2",
            title = "Panen Raya di Bawah Senja",
            caption = "Momen kebersamaan para petani memanen padi organik dengan latar perbukitan sejuk Desa Gondangan.",
            category = "Pertanian",
            photographer = "Siti Rahmawati",
            dateTaken = "23 Des 2026",
            location = "Sawah Terasering Timur",
            drawableKey = "panen_raya",
            aspectRatioHint = 0.88f,
            timestamp = 1798250000000L
        ),
        GalleryItemEntity(
            id = "gal_3",
            title = "Musyawarah di Pendopo Balai Desa",
            caption = "Perwakilan tokoh masyarakat, ibu-ibu, dan pemuda bermufakat merancang program pembangunan tahun 2027.",
            category = "Musyawarah",
            photographer = "Hendra Saputra",
            dateTaken = "25 Des 2026",
            location = "Pendopo Balai Desa",
            drawableKey = "musyawarah_desa",
            aspectRatioHint = 1.15f,
            timestamp = 1798150000000L
        ),
        GalleryItemEntity(
            id = "gal_4",
            title = "Bazar Anyaman & Posyandu Warga",
            caption = "Senyum hangat ibu dan anak saat mengunjungi stan kerajinan bambu lokal di sela pemeriksaan kesehatan.",
            category = "Kemasyarakatan",
            photographer = "Dewi Lestari",
            dateTaken = "20 Des 2026",
            location = "Halaman Balai Dusun",
            drawableKey = "posyandu_warga",
            aspectRatioHint = 0.92f,
            timestamp = 1798050000000L
        ),
        GalleryItemEntity(
            id = "gal_5",
            title = "Lumbung Padi Emas Gondangan",
            caption = "Bulir padi yang menguning serempak menandai keberhasilan program pupuk organik Gapoktan tahun ini.",
            category = "Pertanian",
            photographer = "Arif Wibowo",
            dateTaken = "21 Des 2026",
            location = "Blok Sawah Kulon",
            drawableKey = "panen_raya",
            aspectRatioHint = 1.32f,
            timestamp = 1797950000000L
        ),
        GalleryItemEntity(
            id = "gal_6",
            title = "Sinergi Lintas Generasi",
            caption = "Kebersamaan warga menjaga kebersihan lingkungan sebagai tradisi luhur yang terus diwariskan.",
            category = "Gotong Royong",
            photographer = "Tim Dokumentasi Desa",
            dateTaken = "18 Des 2026",
            location = "Jalur Irigasi Selatan",
            drawableKey = "gotong_royong",
            aspectRatioHint = 0.95f,
            timestamp = 1797850000000L
        ),
        GalleryItemEntity(
            id = "gal_7",
            title = "Produk Kerajinan Tangan PKK",
            caption = "Ragam anyaman bambu dan batik motif alam karya pengrajin desa yang siap menembus pasar daerah.",
            category = "Kemasyarakatan",
            photographer = "Dewi Lestari",
            dateTaken = "17 Des 2026",
            location = "Taman Baca Desa",
            drawableKey = "posyandu_warga",
            aspectRatioHint = 1.2f,
            timestamp = 1797750000000L
        ),
        GalleryItemEntity(
            id = "gal_8",
            title = "Dialog Warga & Perangkat Desa",
            caption = "Suasana diskusi terbuka yang hangat sambil menyeruput teh bersama di bawah rindang pepohonan pendopo.",
            category = "Musyawarah",
            photographer = "Hendra Saputra",
            dateTaken = "15 Des 2026",
            location = "Pendopo Balai Desa",
            drawableKey = "musyawarah_desa",
            aspectRatioHint = 0.9f,
            timestamp = 1797650000000L
        )
    )
}
