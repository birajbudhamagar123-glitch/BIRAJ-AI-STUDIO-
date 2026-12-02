package com.example.model

enum class QuickStyleCategory(val label: String) {
  PORTRAIT("Portrait"),
  CINEMATIC("Cinematic"),
  FANTASY("Fantasy"),
  ANIME("Anime"),
  THREE_D_ART("3D Art"),
  REALISTIC("Realistic"),
  NATURE("Nature"),
  ARCHITECTURE("Architecture"),
}

enum class ExploreCategory(val label: String) {
  TRENDING("Trending"),
  POPULAR("Popular"),
  NEW_STYLES("New Styles"),
  RECOMMENDED("Recommended"),
}

enum class StudioThumbnailKind {
  DRAWABLE_CYBER_TEMPLE,
  DRAWABLE_OBSIDIAN_KOI,
  DRAWABLE_SOLAR_NEBULA,
  DRAWABLE_LUMINOUS_FRAME,
  ART_PORTRAIT_AURORA,
  ART_ANIME_CYBER,
  ART_THREE_D_SCULPTURE,
  ART_REALISTIC_CABIN,
  ART_NATURE_GLOW,
  ART_ARCHITECTURE_MONOLITH,
}

data class StudioStyle(
  val id: String,
  val name: String,
  val tagline: String,
  val description: String,
  val samplePrompt: String,
  val recommendedModel: String,
  val defaultAspectRatio: String,
  val quickCategory: QuickStyleCategory,
  val exploreCategories: Set<ExploreCategory>,
  val thumbnailKind: StudioThumbnailKind,
  val isFavorite: Boolean = false,
)

data class StudioModelOption(
  val id: String,
  val name: String,
  val version: String,
  val thumbnailKind: StudioThumbnailKind,
)

data class FeaturedStudioCreation(
  val title: String,
  val subtitle: String,
  val prompt: String,
  val styleName: String,
  val thumbnailKind: StudioThumbnailKind,
)

data class DemoGeneratedPreview(
  val id: String,
  val title: String,
  val prompt: String,
  val modelName: String,
  val styleName: String,
  val aspectRatio: String,
  val quality: String,
  val thumbnailKind: StudioThumbnailKind,
)

object StudioCatalog {
  val featuredCreation = FeaturedStudioCreation(
    title = "Celestial Himalayan Citadel",
    subtitle = "Golden-hour architectural fantasy · Demo Showcase",
    prompt = "A majestic futuristic Himalayan temple floating above dark storm clouds pierced by golden sunbeams and glowing purple-blue celestial aura",
    styleName = "Fantasy",
    thumbnailKind = StudioThumbnailKind.DRAWABLE_CYBER_TEMPLE,
  )

  val models = listOf(
    StudioModelOption(
      id = "aurora_realism",
      name = "Aurora Realism",
      version = "v2",
      thumbnailKind = StudioThumbnailKind.ART_REALISTIC_CABIN,
    ),
    StudioModelOption(
      id = "vision_pro",
      name = "Vision Pro",
      version = "v1.4",
      thumbnailKind = StudioThumbnailKind.DRAWABLE_SOLAR_NEBULA,
    ),
    StudioModelOption(
      id = "artisan_3d",
      name = "Artisan 3D",
      version = "v1.2",
      thumbnailKind = StudioThumbnailKind.ART_THREE_D_SCULPTURE,
    ),
    StudioModelOption(
      id = "chroma_anime",
      name = "Chroma Anime",
      version = "v3",
      thumbnailKind = StudioThumbnailKind.ART_ANIME_CYBER,
    ),
  )

  val initialStyles = listOf(
    StudioStyle(
      id = "style_portrait",
      name = "Luminous Portrait",
      tagline = "Studio rim light & velvet bokeh",
      description = "Editorial close-up portraiture sculpted with warm gold key lighting and subtle violet-blue atmospheric rim glow.",
      samplePrompt = "Editorial portrait bathed in warm 24k gold rim light and deep indigo studio shadows, 85mm f/1.4 lens, hyper-crisp skin detail",
      recommendedModel = "Aurora Realism",
      defaultAspectRatio = "3:4",
      quickCategory = QuickStyleCategory.PORTRAIT,
      exploreCategories = setOf(ExploreCategory.TRENDING, ExploreCategory.POPULAR, ExploreCategory.RECOMMENDED),
      thumbnailKind = StudioThumbnailKind.ART_PORTRAIT_AURORA,
    ),
    StudioStyle(
      id = "style_cinematic",
      name = "Cinematic Eclipse",
      tagline = "Anamorphic IMAX drama",
      description = "Widescreen film frames with rich shadows, burning amber flares, and deep cosmic contrast.",
      samplePrompt = "Cinematic wide shot of a glowing golden solar eclipse over volcanic peaks, anamorphic lens flare, IMAX 70mm film aesthetic",
      recommendedModel = "Vision Pro",
      defaultAspectRatio = "16:9",
      quickCategory = QuickStyleCategory.CINEMATIC,
      exploreCategories = setOf(ExploreCategory.TRENDING, ExploreCategory.POPULAR),
      thumbnailKind = StudioThumbnailKind.DRAWABLE_SOLAR_NEBULA,
    ),
    StudioStyle(
      id = "style_fantasy",
      name = "Mythic Sanctuary",
      tagline = "Floating citadels & sacred light",
      description = "High-imagination concept art blending ancient temples with luminous mist, ember lanterns, and ethereal skybeams.",
      samplePrompt = "Floating Himalayan sanctuary suspended among dark storm clouds illuminated by amber lanterns and golden rays",
      recommendedModel = "Vision Pro",
      defaultAspectRatio = "3:4",
      quickCategory = QuickStyleCategory.FANTASY,
      exploreCategories = setOf(ExploreCategory.TRENDING, ExploreCategory.RECOMMENDED),
      thumbnailKind = StudioThumbnailKind.DRAWABLE_CYBER_TEMPLE,
    ),
    StudioStyle(
      id = "style_anime",
      name = "Neon Blossom Anime",
      tagline = "Cel-shaded cyber luminescence",
      description = "Crisp anime linework infused with neon violet skies, electric cyan reflections, and glowing amber highlights.",
      samplePrompt = "Vibrant anime rooftop skyline at twilight with glowing purple-blue neon rain reflections and warm gold lanterns",
      recommendedModel = "Chroma Anime",
      defaultAspectRatio = "3:4",
      quickCategory = QuickStyleCategory.ANIME,
      exploreCategories = setOf(ExploreCategory.NEW_STYLES, ExploreCategory.POPULAR),
      thumbnailKind = StudioThumbnailKind.ART_ANIME_CYBER,
    ),
    StudioStyle(
      id = "style_3d_art",
      name = "Molten Gold 3D",
      tagline = "Sculptural liquid metal renders",
      description = "Museum-grade 3D octane sculptures forged from liquid 24k gold, obsidian glass, and glowing ember accents.",
      samplePrompt = "Sculptural liquid-gold and molten-orange koi gliding through glossy pitch-black obsidian water, macro 3D studio render",
      recommendedModel = "Artisan 3D",
      defaultAspectRatio = "1:1",
      quickCategory = QuickStyleCategory.THREE_D_ART,
      exploreCategories = setOf(ExploreCategory.TRENDING, ExploreCategory.NEW_STYLES),
      thumbnailKind = StudioThumbnailKind.DRAWABLE_OBSIDIAN_KOI,
    ),
    StudioStyle(
      id = "style_realistic",
      name = "Aurora Realism",
      tagline = "True-to-life golden hour photography",
      description = "Ultra-sharp photorealistic landscapes and scenes with natural dynamic range, crisp textures, and sunset warmth.",
      samplePrompt = "A cozy cabin in the mountains at sunset, golden hour reflections on an alpine lake, cinematic lighting, ultra detailed",
      recommendedModel = "Aurora Realism",
      defaultAspectRatio = "16:9",
      quickCategory = QuickStyleCategory.REALISTIC,
      exploreCategories = setOf(ExploreCategory.POPULAR, ExploreCategory.RECOMMENDED),
      thumbnailKind = StudioThumbnailKind.ART_REALISTIC_CABIN,
    ),
    StudioStyle(
      id = "style_nature",
      name = "Bioluminescent Wilds",
      tagline = "Enchanted dusk flora & mist",
      description = "Dreamlike nocturnal forests glowing with electric blue spores, amethyst mist, and warm firefly embers.",
      samplePrompt = "Ancient misty mountain forest at midnight lit by bioluminescent blue flora and warm golden fireflies",
      recommendedModel = "Aurora Realism",
      defaultAspectRatio = "3:4",
      quickCategory = QuickStyleCategory.NATURE,
      exploreCategories = setOf(ExploreCategory.NEW_STYLES, ExploreCategory.RECOMMENDED),
      thumbnailKind = StudioThumbnailKind.ART_NATURE_GLOW,
    ),
    StudioStyle(
      id = "style_architecture",
      name = "Obsidian Monolith",
      tagline = "Brutalist luxury geometry",
      description = "Sleek futuristic monoliths of brushed black basalt, warm copper light slits, and dramatic atmospheric depth.",
      samplePrompt = "Minimalist brutalist obsidian museum pavilion with glowing gold architectural light strips at dusk, wide angle",
      recommendedModel = "Artisan 3D",
      defaultAspectRatio = "3:4",
      quickCategory = QuickStyleCategory.ARCHITECTURE,
      exploreCategories = setOf(ExploreCategory.NEW_STYLES, ExploreCategory.RECOMMENDED),
      thumbnailKind = StudioThumbnailKind.ART_ARCHITECTURE_MONOLITH,
    ),
  )
}
