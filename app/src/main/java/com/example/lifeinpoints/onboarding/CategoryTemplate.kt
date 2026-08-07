package com.example.lifeinpoints.onboarding

import androidx.annotation.StringRes
import com.example.lifeinpoints.R

/**
 * Стартовый шаблон категорий, который пользователь может выбрать в онбординге.
 *
 * Имена категорий хранятся как ресурсы, чтобы карточки показывались на языке
 * устройства. В базу категории попадают уже готовой строкой — так же, как если
 * бы пользователь добавил их вручную, поэтому их можно свободно переименовывать
 * и удалять.
 */
data class CategoryTemplate(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    @StringRes val categoryNameRes: List<Int>
)

object CategoryTemplates {

    val BALANCED = CategoryTemplate(
        id = "balanced",
        titleRes = R.string.category_template_balanced_title,
        descriptionRes = R.string.category_template_balanced_subtitle,
        categoryNameRes = listOf(
            R.string.cat_health,
            R.string.cat_work,
            R.string.cat_education,
            R.string.cat_networking,
            R.string.cat_personal_life
        )
    )

    val PRODUCTIVITY = CategoryTemplate(
        id = "productivity",
        titleRes = R.string.category_template_productivity_title,
        descriptionRes = R.string.category_template_productivity_subtitle,
        categoryNameRes = listOf(
            R.string.cat_work,
            R.string.cat_education,
            R.string.cat_planning,
            R.string.cat_sport
        )
    )

    val WELLBEING = CategoryTemplate(
        id = "wellbeing",
        titleRes = R.string.category_template_wellbeing_title,
        descriptionRes = R.string.category_template_wellbeing_subtitle,
        categoryNameRes = listOf(
            R.string.cat_sport,
            R.string.cat_nutrition,
            R.string.cat_sleep,
            R.string.cat_rest
        )
    )

    val ALL = listOf(BALANCED, PRODUCTIVITY, WELLBEING)
}
