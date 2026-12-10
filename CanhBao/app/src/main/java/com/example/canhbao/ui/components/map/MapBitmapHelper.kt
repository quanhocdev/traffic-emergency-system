package com.example.canhbao.ui.components.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import com.example.canhbao.R
import com.mapbox.geojson.Point
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

fun createCameraIcon(context: Context): Bitmap {
    return try {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = false }
        val originalBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.camera, options)
        val targetSize = 90
        Bitmap.createScaledBitmap(originalBitmap, targetSize, targetSize, true)
    } catch (e: Exception) {
        e.printStackTrace()
        val fallback = Bitmap.createBitmap(70, 70, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(fallback)
        canvas.drawColor(android.graphics.Color.BLACK)
        fallback
    }
}

fun createTruSoMarkerBitmap(context: Context): Bitmap {
    return try {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = false }
        val originalBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.tru_so, options)
        val targetSize = 100
        Bitmap.createScaledBitmap(originalBitmap, targetSize, targetSize, true)
    } catch (e: Exception) {
        e.printStackTrace()
        val fallback = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(fallback)
        canvas.drawColor(android.graphics.Color.BLUE)
        fallback
    }
}

fun createCirclePoints(center: Point, radiusInMeters: Double): List<Point> {
    val degreesBetweenPoints = 8
    val numberOfPoints = 360 / degreesBetweenPoints
    val distRadians = radiusInMeters / 6371008.8
    val centerLatRadians = Math.toRadians(center.latitude())
    val centerLonRadians = Math.toRadians(center.longitude())
    val points = mutableListOf<Point>()

    for (index in 0 until numberOfPoints) {
        val angle = Math.toRadians((index * degreesBetweenPoints).toDouble())
        val latitudeRadians = asin(
            sin(centerLatRadians) * cos(distRadians) +
                    cos(centerLatRadians) * sin(distRadians) * cos(angle)
        )
        val longitudeRadians = centerLonRadians + atan2(
            sin(angle) * sin(distRadians) * cos(centerLatRadians),
            cos(distRadians) - sin(centerLatRadians) * sin(latitudeRadians)
        )
        points.add(
            Point.fromLngLat(
                Math.toDegrees(longitudeRadians),
                Math.toDegrees(latitudeRadians)
            )
        )
    }
    points.add(points[0])
    return points
}