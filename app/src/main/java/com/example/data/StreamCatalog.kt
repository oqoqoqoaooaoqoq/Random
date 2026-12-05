package com.example.data

object StreamCatalog {
    val featuredChannels: List<StreamChannel> = listOf(
        StreamChannel(
            id = "ch_big_buck_bunny",
            title = "Big Buck Bunny",
            category = "Animation Showcase",
            description = "Open-source Blender Foundation 3D animated short stream for adaptive playback testing.",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            durationLabel = "09:56",
            qualityLabel = "HD • MP4",
        ),
        StreamChannel(
            id = "ch_sintel",
            title = "Sintel",
            category = "Cinema Short",
            description = "Fantasy short film mastered by the Blender Institute with rich dark cinema contrast.",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            durationLabel = "14:48",
            qualityLabel = "HD • MP4",
        ),
        StreamChannel(
            id = "ch_tears_of_steel",
            title = "Tears of Steel",
            category = "Sci-Fi VFX",
            description = "Live-action & CGI sci-fi short filmed in Amsterdam with dynamic visual effects.",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            durationLabel = "12:14",
            qualityLabel = "HD • MP4",
        ),
        StreamChannel(
            id = "ch_elephants_dream",
            title = "Elephants Dream",
            category = "Experimental",
            description = "First Blender open movie featuring surreal mechanical world design.",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            durationLabel = "10:53",
            qualityLabel = "HD • MP4",
        ),
    )
}
