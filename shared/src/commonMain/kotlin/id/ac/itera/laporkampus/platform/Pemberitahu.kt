package id.ac.itera.laporkampus.platform

interface Pemberitahu {
    fun tampilkan(judul: String, isi: String)
}

class PemberitahuPalsu : Pemberitahu {
    val pesanTerkirim: MutableList<String> = mutableListOf()

    override fun tampilkan(judul: String, isi: String) {
        pesanTerkirim.add("$judul: $isi")
    }
}
