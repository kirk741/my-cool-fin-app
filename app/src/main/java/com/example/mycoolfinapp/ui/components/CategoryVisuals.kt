package com.example.mycoolfinapp.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import compose.icons.TablerIcons
import compose.icons.tablericons.Basket
import compose.icons.tablericons.Bike
import compose.icons.tablericons.Book
import compose.icons.tablericons.Briefcase
import compose.icons.tablericons.Brush
import compose.icons.tablericons.Bus
import compose.icons.tablericons.Camera
import compose.icons.tablericons.Car
import compose.icons.tablericons.Cash
import compose.icons.tablericons.Clock
import compose.icons.tablericons.CreditCard
import compose.icons.tablericons.CurrencyDollar
import compose.icons.tablericons.Diamond
import compose.icons.tablericons.Droplet
import compose.icons.tablericons.Gift
import compose.icons.tablericons.Heart
import compose.icons.tablericons.Home
import compose.icons.tablericons.IceCream
import compose.icons.tablericons.Movie
import compose.icons.tablericons.Mug
import compose.icons.tablericons.Music
import compose.icons.tablericons.Phone
import compose.icons.tablericons.Pill
import compose.icons.tablericons.Pizza
import compose.icons.tablericons.Plane
import compose.icons.tablericons.Plus
import compose.icons.tablericons.Receipt
import compose.icons.tablericons.ReportMoney
import compose.icons.tablericons.Run
import compose.icons.tablericons.Scissors
import compose.icons.tablericons.ShoppingCart
import compose.icons.tablericons.SmartHome
import compose.icons.tablericons.Star
import compose.icons.tablericons.Swimming
import compose.icons.tablericons.Ticket
import compose.icons.tablericons.Tools
import compose.icons.tablericons.ToolsKitchen
import compose.icons.tablericons.Train
import compose.icons.tablericons.Tree
import compose.icons.tablericons.Trophy
import compose.icons.tablericons.Video
import compose.icons.tablericons.Wallet
import compose.icons.tablericons.Wifi
import com.example.mycoolfinapp.ui.theme.CategoryColors

fun parseColor(hex: String): Color {
    val clean = hex.removePrefix("#")
    return try {
        Color(android.graphics.Color.parseColor("#$clean"))
    } catch (_: Exception) {
        CategoryColors[0]
    }
}

fun colorToHex(color: Color): String =
    "#%06X".format(color.toArgb() and 0xFFFFFF)

fun iconNameToVector(name: String): ImageVector? = when (name) {
    "ShoppingCart" -> TablerIcons.ShoppingCart
    "Home" -> TablerIcons.Home
    "Car" -> TablerIcons.Car
    "Tools" -> TablerIcons.Tools
    "ToolsKitchen" -> TablerIcons.ToolsKitchen
    "Mug" -> TablerIcons.Mug
    "Pizza" -> TablerIcons.Pizza
    "Wallet" -> TablerIcons.Wallet
    "Cash" -> TablerIcons.Cash
    "CreditCard" -> TablerIcons.CreditCard
    "Plane" -> TablerIcons.Plane
    "Train" -> TablerIcons.Train
    "Bus" -> TablerIcons.Bus
    "Bike" -> TablerIcons.Bike
    "Book" -> TablerIcons.Book
    "Phone" -> TablerIcons.Phone
    "Pill" -> TablerIcons.Pill
    "Music" -> TablerIcons.Music
    "Movie" -> TablerIcons.Movie
    "Trophy" -> TablerIcons.Trophy
    "Gift" -> TablerIcons.Gift
    "Star" -> TablerIcons.Star
    "Heart" -> TablerIcons.Heart
    "Tree" -> TablerIcons.Tree
    "Droplet" -> TablerIcons.Droplet
    "Camera" -> TablerIcons.Camera
    "Scissors" -> TablerIcons.Scissors
    "Receipt" -> TablerIcons.Receipt
    "Ticket" -> TablerIcons.Ticket
    "Brush" -> TablerIcons.Brush
    "Briefcase" -> TablerIcons.Briefcase
    "CurrencyDollar" -> TablerIcons.CurrencyDollar
    "ReportMoney" -> TablerIcons.ReportMoney
    "SmartHome" -> TablerIcons.SmartHome
    "Basket" -> TablerIcons.Basket
    "Run" -> TablerIcons.Run
    "Swimming" -> TablerIcons.Swimming
    "Diamond" -> TablerIcons.Diamond
    "Wifi" -> TablerIcons.Wifi
    "Clock" -> TablerIcons.Clock
    "IceCream" -> TablerIcons.IceCream
    "Video" -> TablerIcons.Video
    else -> null
}
