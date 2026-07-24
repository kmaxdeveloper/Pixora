package uz.kmax.pixora.domain.user

import uz.kmax.pixora.R

enum class Achievement(
    val id: String,
    val titleRes: Int,
    val iconRes: Int,
    val description: String
) {
    FIRST_WIN("first_win", R.string.achievement_first_win, R.drawable.image_achievements, "Birinchi darajani muvaffaqiyatli yakunladingiz!"),
    LEVEL_10("level_10", R.string.achievement_level_10, R.drawable.image_level, "10-darajaga yetib keldingiz!"),
    LEVEL_50("level_50", R.string.achievement_level_50, R.drawable.image_star_coin_p, "50-darajaga yetib keldingiz! O'yin ustasi!"),
    COIN_500("coin_500", R.string.achievement_coin_500, R.drawable.image_leaf_coin_p, "500 tanga yig'ishga muvaffaq bo'ldingiz!"),
    NO_ADS_BUYER("no_ads", R.string.achievement_no_ads, R.drawable.ic_remove_ads, "Reklamalarni o'chirib, o'yinni qo'llab-quvvatladingiz!")
}