package com.aa.android.pokedex.model

import androidx.annotation.ColorInt
import androidx.compose.ui.graphics.Color
import com.aa.android.pokedex.R
import com.aa.android.pokedex.ui.theme.*


enum class Type(val color: Color, @ColorInt val colorInt: Int) {
    NORMAL(TypeNormal, R.color.typeNormal),
    FIRE(TypeFire, R.color.typeFire),
    FIGHTING(TypeFighting, R.color.typeFighting),
    WATER(TypeWater, R.color.typeWater),
    FLYING(TypeFlying, R.color.typeFlying),
    GRASS(TypeGrass, R.color.typeGrass),
    POISON(TypePoison, R.color.typePoison),
    ELECTRIC(TypeElectric, R.color.typeElectric),
    GROUND(TypeGround, R.color.typeGround),
    PSYCHIC(TypePsychic, R.color.typePsychic),
    ROCK(TypeRock, R.color.typeRock),
    ICE(TypeIce, R.color.typeIce),
    BUG(TypeBug, R.color.typeBug),
    DRAGON(TypeDragon, R.color.typeDragon),
    GHOST(TypeGhost, R.color.typeGhost),
    DARK(TypeDark, R.color.typeDark),
    STEEL(TypeSteel, R.color.typeSteel),
    FAIRY(TypeFairy, R.color.typeFairy),
    SHADOW(TypeShadow, R.color.typeShadow),
    UNKNOWN(TypeUnknown, R.color.typeUnknown);

    companion object {

        fun getColor(name: String): Color {
            return valueOf(name).color
        }

        @ColorInt
        fun getColorInt(name: String): Int {
            return valueOf(name).colorInt
        }
    }
}