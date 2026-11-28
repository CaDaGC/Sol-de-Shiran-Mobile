package pe.edu.upeu.solshiranmobile

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform