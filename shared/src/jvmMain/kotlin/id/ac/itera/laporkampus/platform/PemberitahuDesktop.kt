package id.ac.itera.laporkampus.platform

class PemberitahuDesktop : Pemberitahu {
    override fun tampilkan(judul: String, isi: String) {
        println("[Notifikasi] $judul: $isi")
    }
}
