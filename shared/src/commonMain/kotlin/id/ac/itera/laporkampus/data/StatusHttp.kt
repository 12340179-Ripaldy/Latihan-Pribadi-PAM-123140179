package id.ac.itera.laporkampus.data

fun artiStatus(kode: Int): String = when (kode) {
    in 200..299 -> "Berhasil ($kode)"
    in 300..399 -> "Dialihkan / Redirect ($kode)"
    in 400..499 -> "Kesalahan di klien ($kode)"
    in 500..599 -> "Kesalahan di server ($kode)"
    else -> "Kode status tidak dikenal ($kode)"
}
