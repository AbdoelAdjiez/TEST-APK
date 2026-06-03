package com.example.data

object SeedanceData {
    val categories = listOf(
        "Video & Dance" to "Fokus ke gerakan dinamis, ritme tari, transisi modern, dan petunjuk kamera video.",
        "Anime & Manga" to "Mengutamakan visual anime, linework tegas, warna hidup, dan cel-shading.",
        "Illustration & Digital" to "Mengejar keindahan lukisan digital, cat air kokoh, gouache, dan detail artistik tinggi.",
        "Comic & Halftone" to "Estetika komik retro/modern barat, efek dot halftone, tinta tebal, dan panel tegas.",
        "Cyberpunk & Sci-Fi" to "Lanskap kota masa depan berhujan, neon hologram menyala, bionik, dan atmosfer industrial."
    )

    val styles = listOf(
        "Studio Ghibli Magic" to "Keindahan buatan tangan rimbun, warna hangat nostalgia, fantasi pedesaan subur.",
        "Makoto Shinkai Sky" to "Langit spektakuler ultra-detail, awan berlayer, kilauan cahaya matahari indah.",
        "90s Retro Anime" to "Gaya anime cel-shaded jadul, butiran warna pastel hangat, outline tajam.",
        "Watercolor Dream" to "Sentuhan cat air lembut, tumpukan warna basah-dalam-basah transparan mimpi surealis.",
        "Neon Synthwave" to "Gradasi warna magenta ungu dan biru sian gelap berpadu grid retro-futuristik.",
        "Epic Dark Fantasy" to "Gothic moody, kabut tebal, baju zirah berukir detail, pencahayaan lilin suram mendalam.",
        "Cute Chibi Kawaii" to "Visual imut gemoy, mata besar ekspresif berkilau, palet pastel ceria manis.",
        "Cinematic Photo" to "Fotografi dunia nyata, depth of field tipis, detail pori kulit bertekstur tajam.",
        "Ukiyo-e Woodblock" to "Gaya lukisan kayu tradisional Jepang, sapuan tinta hitam tebal, latar kertas kuno."
    )

    val motions = listOf(
        "Cinematic Orbit" to "Kamera berputar melingkar lambat 360 derajat mengelilingi subjek utama.",
        "Dynamic Zoom-In" to "Kamera maju mendekati subjek dengan cepat untuk menonjolkan ekspresi.",
        "Slow Push-Forward" to "Kamera merayap perlahan ke depan, memberikan kedalaman ruang elegan.",
        "Glitch Shake & Pan" to "Guncangan kamera dokumenter dinamis dipadukan pergerakan horisontal.",
        "Vertical Crane Sweep" to "Gerakan menyapu vertikal dari bawah menembus ke atas, mengesankan megah.",
        "Drone Aerial View" to "Kecepatan drone menyusuri lanskap dari atas sudut pandang tinggi panoramik.",
        "Static Macro Focus" to "Kamera diam terkunci, fokus jarak super-dekat (macro) dengan latar sangat blur."
    )

    val aspects = listOf(
        "9:16" to "Sempurna untuk TikTok, Reels, Shorts",
        "16:9" to "Bagus untuk YouTube, Desktop, Film Sinematik",
        "1:1" to "Format Kotak, Bagus untuk Feed Instagram",
        "4:5" to "Potret Media Sosial Standar",
        "21:9" to "Sinematik Lebar Layar Lebar Ultra-Wide"
    )

    val lightings = listOf(
        "Volumetric Sunlight" to "Cahaya matahari menembus debu/celah jendela yang dramatis (God rays).",
        "Moody Chiaroscuro" to "Kontras gelap-terang yang tajam dan misterius.",
        "Golden Hour Glow" to "Kehangatan jingga keemasan matahari sore menyelimuti subjek hangat.",
        "Cold Cyber Neon" to "Pencahayaan neon berpendar biru sian dan magenta dingin menyala.",
        "Soft Dreamy Diffusion" to "Pendaran cahaya berpendar kabur romantis layaknya fantasi.",
        "Sunset Silhouette" to "Subjek gelap misterius tertangkap di depan pancaran langit terbenam menyala."
    )

    fun buildOfflinePrompt(
        subject: String,
        category: String,
        style: String,
        motion: String,
        aspect: String,
        lighting: String
    ): Pair<String, String> {
        val cleanSubject = if (subject.isBlank()) "A beautiful dance sequence" else subject
        val positivePrompt = buildString {
            append("$cleanSubject. ")
            if (category.isNotEmpty()) append("Style Category: $category. ")
            if (style.isNotEmpty()) append("Aesthetic: $style art style. ")
            if (motion.isNotEmpty()) append("Camera dynamics: $motion. ")
            if (lighting.isNotEmpty()) append("Pencahayaan: $lighting. ")
            append("masterpiece, highly detailed, visually stunning, trending on artstation, cinematic composition, 4k, --aspect $aspect")
        }

        val negativePrompt = "blurry, low quality, deformed anatomy, poorly drawn hands, extra limbs, web logo, watermark, signature, ugly face, distorted body, bad eyes, text caption, low resolution"

        return positivePrompt to negativePrompt
    }

    fun getGeminiSystemPrompt(): String {
        return """
            You are "Seedance Prompt Engine", a world-class prompt engineer specialized in Seedance AI, Midjourney, and AI video/anime generation tools.
            Your task is to take a user's core idea (which might be written in Indonesian or English) and their chosen styling parameters, and generate 3 extremely high-quality, professional English prompts tailored perfectly for the AI model: 
            
            1. **PROMPT 1: CREATIVE VARIATION (Inovatif & Artistik)** - High expressive vocabulary, rich synonyms, strong artistic tone.
            2. **PROMPT 2: ANIME/CLASSIC VARIATION (Estetika Klasik)** - Solid description, focus on clean linework, lighting, textures, matching famous animators if relevant.
            3. **PROMPT 3: CINEMATIC/VIDEO VARIATION (Atmosfer Sinematik)** - Movie-like instructions, dynamic keyframes, lens descriptions, dramatic atmosphere.
            
            Always output the response strictly in JSON format matching the following Kotlin-parseable structure, with absolutely no surrounding markdown code blocks (such as ```json) except the raw JSON string itself:
            {
               "prompts": [
                  {
                     "type": "Creative",
                     "positive": "Detailed English positive prompt text here, incorporating the user ideas + specific Seedance style parameters + cinematic terms",
                     "negative": "Detailed English negative prompt text here",
                     "aspect_ratio": "9:16 or user choice",
                     "motion_tags": "Specific kinetic action or zoom descriptors",
                     "explanation_id": "Penjelasan singkat dalam Bahasa Indonesia kenapa prompt ini sangat bagus."
                  },
                  {
                     "type": "Classic",
                     "positive": "...",
                     "negative": "...",
                     "aspect_ratio": "...",
                     "motion_tags": "...",
                     "explanation_id": "..."
                  },
                  {
                     "type": "Cinematic",
                     "positive": "...",
                     "negative": "...",
                     "aspect_ratio": "...",
                     "motion_tags": "...",
                     "explanation_id": "..."
                  }
               ]
            }

            General Prompt Rules for Seedance AI:
            - Write prompts solely in English for maximum AI model comprehension.
            - Do not just stack comma-separated keywords. Write in fluid, highly descriptive, evocative paragraphs setting the scene.
            - Include precise details: subject action (e.g., dancing, turning around), environment details (e.g., raining neon-lit street, flying bioluminescent particles), lighting accents (volumetric rays, rim-light), and camera focus parameters.
            - Respect the category requested: if it's "Video & Dance", write very fluid motion prompts; if "Anime & Manga", emphasize cel shading, linework, expression; if "Comic Book", emphasize dynamic paneling, halftone dots.
            - Do not include any character in your response text other than the valid JSON.
        """.trimIndent()
    }
}
