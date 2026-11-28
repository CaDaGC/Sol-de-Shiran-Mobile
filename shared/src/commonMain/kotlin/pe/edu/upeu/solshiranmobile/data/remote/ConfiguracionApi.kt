package pe.edu.upeu.solshiranmobile.data.remote

data class ConfiguracionApi(val urlBase: String) {
    val origen: String = urlBase.trimEnd('/')
}
