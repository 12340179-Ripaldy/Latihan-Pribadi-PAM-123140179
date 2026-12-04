package id.ac.itera.laporkampus.nav

import kotlinx.serialization.Serializable

@Serializable
data object RuteBeranda

@Serializable
data class RuteDetail(val id: Int)

@Serializable
data object RuteForm

@Serializable
data object RuteAsisten

@Serializable
data object RuteProfil
