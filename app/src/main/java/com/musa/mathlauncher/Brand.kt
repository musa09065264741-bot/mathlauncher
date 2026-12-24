package com.musa.mathlauncher

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable

// Points of the logo, on a 108 x 108 canvas. They are the same numbers that
// the app icon files (ic_launcher_foreground.xml) are made from.
private val LOGO_LEFT_LEG = floatArrayOf(
    34.13f, 39.98f, 41.33f, 48.2f, 40.25f, 59.8f, 30.04f, 66.1f
)
private val LOGO_DIAGONAL = floatArrayOf(
    38.81f, 34.99f, 59.05f, 54.69f, 53.64f, 59.8f, 34.13f, 39.98f
)
private val LOGO_SILVER = floatArrayOf(
    54.06f, 49.59f, 68.18f, 35.35f, 72.86f, 40.88f, 59.05f, 54.69f
)
private val LOGO_RIGHT_LEG = floatArrayOf(
    65.24f, 50.01f, 72.86f, 42.38f, 77.97f, 72.11f, 65.48f, 63.82f
)
private val LOGO_RING_BASE = floatArrayOf(
    74.06f, 37.93f, 74.4f, 37.87f, 74.73f, 37.81f, 75.06f, 37.73f, 75.39f, 37.66f, 75.72f, 37.59f, 76.05f, 37.52f, 76.4f, 37.45f,
    76.75f, 37.39f, 77.12f, 37.34f, 77.5f, 37.29f, 77.88f, 37.25f, 78.28f, 37.2f, 78.67f, 37.17f, 79.06f, 37.14f, 79.44f, 37.13f,
    79.81f, 37.13f, 80.16f, 37.13f, 80.51f, 37.15f, 80.85f, 37.18f, 81.19f, 37.22f, 81.52f, 37.27f, 81.84f, 37.34f, 82.16f, 37.42f,
    82.46f, 37.52f, 82.76f, 37.64f, 83.04f, 37.79f, 83.31f, 37.95f, 83.56f, 38.12f, 83.8f, 38.3f, 84.02f, 38.5f, 84.23f, 38.7f,
    84.43f, 38.91f, 84.61f, 39.13f, 84.78f, 39.36f, 84.94f, 39.61f, 85.09f, 39.87f, 85.22f, 40.14f, 85.33f, 40.42f, 85.42f, 40.72f,
    85.49f, 41.02f, 85.54f, 41.33f, 85.57f, 41.64f, 85.58f, 41.96f, 85.57f, 42.29f, 85.54f, 42.62f, 85.49f, 42.95f, 85.42f, 43.28f,
    85.34f, 43.6f, 85.24f, 43.9f, 85.12f, 44.21f, 84.99f, 44.52f, 84.84f, 44.84f, 84.65f, 45.17f, 84.44f, 45.5f, 84.19f, 45.82f,
    83.91f, 46.14f, 83.6f, 46.44f, 83.26f, 46.72f, 82.92f, 46.99f, 82.55f, 47.24f, 82.18f, 47.49f, 81.79f, 47.75f, 81.38f, 48f,
    80.95f, 48.27f, 80.49f, 48.56f, 80f, 48.86f, 79.48f, 49.18f, 78.94f, 49.49f, 78.38f, 49.81f, 77.82f, 50.13f, 77.24f, 50.46f,
    76.67f, 50.78f, 76.1f, 51.08f, 75.53f, 51.38f, 74.98f, 51.66f, 74.41f, 51.95f, 73.82f, 52.24f, 73.21f, 52.56f, 72.55f, 52.91f,
    71.84f, 53.3f, 71.06f, 53.75f, 70.22f, 54.25f, 69.32f, 54.79f, 68.39f, 55.36f, 67.43f, 55.93f, 66.47f, 56.5f, 65.51f, 57.05f,
    64.57f, 57.56f, 63.65f, 58.03f, 62.73f, 58.49f, 61.82f, 58.93f, 60.91f, 59.35f, 60f, 59.77f, 59.1f, 60.18f, 58.19f, 60.58f,
    57.29f, 60.98f, 56.38f, 61.39f, 55.45f, 61.79f, 54.52f, 62.2f, 53.6f, 62.59f, 52.68f, 62.98f, 51.78f, 63.35f, 50.9f, 63.71f,
    50.06f, 64.06f, 49.25f, 64.39f, 48.47f, 64.7f, 47.71f, 65f, 46.97f, 65.29f, 46.23f, 65.58f, 45.49f, 65.85f, 44.75f, 66.11f,
    43.99f, 66.36f, 43.22f, 66.6f, 42.44f, 66.84f, 41.65f, 67.06f, 40.87f, 67.27f, 40.1f, 67.47f, 39.35f, 67.66f, 38.62f, 67.83f,
    37.92f, 68f, 37.25f, 68.16f, 36.6f, 68.3f, 35.98f, 68.44f, 35.37f, 68.56f, 34.78f, 68.67f, 34.2f, 68.78f, 33.62f, 68.88f,
    33.06f, 68.97f, 32.49f, 69.07f, 31.94f, 69.16f, 31.38f, 69.24f, 30.83f, 69.32f, 30.29f, 69.39f, 29.76f, 69.44f, 29.23f, 69.48f,
    28.72f, 69.5f, 28.22f, 69.49f, 27.73f, 69.48f, 27.25f, 69.45f, 26.78f, 69.4f, 26.32f, 69.33f, 25.88f, 69.24f, 25.45f, 69.12f,
    25.03f, 68.97f, 24.64f, 68.78f, 24.28f, 68.56f, 23.96f, 68.31f, 23.67f, 68.04f, 23.42f, 67.77f, 23.21f, 67.49f, 23.02f, 67.22f,
    22.85f, 66.94f, 22.71f, 66.65f, 22.59f, 66.35f, 22.5f, 66.04f, 22.45f, 65.73f, 22.42f, 65.43f, 22.42f, 65.13f, 22.44f, 64.84f,
    22.48f, 64.54f, 22.54f, 64.23f, 22.63f, 63.93f, 22.75f, 63.63f, 22.88f, 63.35f, 23.02f, 63.07f, 23.16f, 62.8f, 23.31f, 62.54f,
    23.45f, 62.28f, 23.61f, 62.01f, 23.78f, 61.74f, 23.96f, 61.47f, 24.14f, 61.2f, 24.32f, 60.94f, 24.5f, 60.69f, 24.67f, 60.45f,
    24.84f, 60.22f, 24.99f, 60.01f, 25.13f, 59.83f, 25.26f, 59.66f, 25.39f, 59.5f, 25.53f, 59.33f, 25.67f, 59.16f, 25.83f, 58.97f,
    26f, 58.75f, 26.21f, 58.5f, 26.44f, 58.21f, 26.68f, 57.9f, 26.94f, 57.58f, 27.19f, 57.27f, 27.45f, 56.96f, 27.69f, 56.67f,
    27.91f, 56.42f, 28.11f, 56.2f, 28.3f, 56f, 28.48f, 55.82f, 28.65f, 55.65f, 28.82f, 55.49f, 28.99f, 55.33f, 29.15f, 55.17f,
    29.32f, 54.99f, 29.32f, 54.99f, 29.17f, 55.18f, 29.02f, 55.36f, 28.87f, 55.54f, 28.73f, 55.72f, 28.58f, 55.91f, 28.43f, 56.11f,
    28.27f, 56.33f, 28.09f, 56.57f, 27.9f, 56.84f, 27.69f, 57.14f, 27.46f, 57.47f, 27.23f, 57.8f, 27f, 58.14f, 26.78f, 58.46f,
    26.57f, 58.77f, 26.39f, 59.04f, 26.23f, 59.27f, 26.09f, 59.48f, 25.96f, 59.66f, 25.85f, 59.83f, 25.74f, 60f, 25.63f, 60.17f,
    25.52f, 60.36f, 25.39f, 60.57f, 25.26f, 60.82f, 25.13f, 61.07f, 24.99f, 61.34f, 24.85f, 61.62f, 24.72f, 61.9f, 24.59f, 62.18f,
    24.48f, 62.45f, 24.38f, 62.71f, 24.28f, 62.98f, 24.19f, 63.26f, 24.1f, 63.52f, 24.03f, 63.78f, 23.97f, 64.03f, 23.93f, 64.26f,
    23.91f, 64.47f, 23.91f, 64.66f, 23.93f, 64.86f, 23.96f, 65.05f, 23.99f, 65.23f, 24.05f, 65.4f, 24.11f, 65.55f, 24.18f, 65.7f,
    24.27f, 65.84f, 24.38f, 65.98f, 24.51f, 66.14f, 24.66f, 66.3f, 24.82f, 66.46f, 25f, 66.61f, 25.18f, 66.75f, 25.38f, 66.88f,
    25.58f, 66.98f, 25.8f, 67.08f, 26.06f, 67.16f, 26.36f, 67.24f, 26.69f, 67.32f, 27.06f, 67.38f, 27.45f, 67.43f, 27.86f, 67.47f,
    28.29f, 67.5f, 28.72f, 67.51f, 29.17f, 67.52f, 29.63f, 67.5f, 30.12f, 67.48f, 30.62f, 67.44f, 31.15f, 67.39f, 31.68f, 67.33f,
    32.23f, 67.26f, 32.79f, 67.19f, 33.35f, 67.12f, 33.91f, 67.04f, 34.48f, 66.95f, 35.06f, 66.86f, 35.65f, 66.75f, 36.26f, 66.64f,
    36.88f, 66.51f, 37.54f, 66.36f, 38.23f, 66.2f, 38.95f, 66.03f, 39.69f, 65.85f, 40.44f, 65.65f, 41.21f, 65.44f, 41.97f, 65.22f,
    42.73f, 65f, 43.48f, 64.76f, 44.2f, 64.52f, 44.92f, 64.26f, 45.64f, 64f, 46.36f, 63.73f, 47.09f, 63.44f, 47.84f, 63.14f,
    48.62f, 62.83f, 49.42f, 62.5f, 50.27f, 62.16f, 51.14f, 61.8f, 52.03f, 61.43f, 52.94f, 61.05f, 53.86f, 60.65f, 54.78f, 60.26f,
    55.7f, 59.85f, 56.6f, 59.45f, 57.5f, 59.04f, 58.4f, 58.64f, 59.3f, 58.23f, 60.19f, 57.81f, 61.08f, 57.39f, 61.97f, 56.95f,
    62.86f, 56.5f, 63.74f, 56.03f, 64.64f, 55.52f, 65.56f, 54.97f, 66.49f, 54.39f, 67.43f, 53.8f, 68.35f, 53.21f, 69.24f, 52.65f,
    70.09f, 52.12f, 70.88f, 51.64f, 71.61f, 51.21f, 72.28f, 50.84f, 72.91f, 50.5f, 73.49f, 50.18f, 74.05f, 49.89f, 74.59f, 49.6f,
    75.13f, 49.3f, 75.67f, 49f, 76.22f, 48.67f, 76.77f, 48.34f, 77.32f, 48.01f, 77.85f, 47.68f, 78.37f, 47.36f, 78.87f, 47.04f,
    79.34f, 46.74f, 79.79f, 46.45f, 80.21f, 46.18f, 80.61f, 45.92f, 80.98f, 45.68f, 81.32f, 45.45f, 81.63f, 45.23f, 81.91f, 45.03f,
    82.15f, 44.83f, 82.36f, 44.63f, 82.54f, 44.43f, 82.69f, 44.23f, 82.83f, 44.03f, 82.95f, 43.83f, 83.06f, 43.62f, 83.16f, 43.41f,
    83.25f, 43.18f, 83.33f, 42.96f, 83.4f, 42.75f, 83.45f, 42.54f, 83.5f, 42.33f, 83.52f, 42.12f, 83.54f, 41.91f, 83.55f, 41.71f,
    83.55f, 41.52f, 83.54f, 41.33f, 83.51f, 41.16f, 83.48f, 40.99f, 83.44f, 40.82f, 83.38f, 40.65f, 83.31f, 40.48f, 83.23f, 40.31f,
    83.14f, 40.13f, 83.04f, 39.96f, 82.93f, 39.79f, 82.81f, 39.62f, 82.68f, 39.45f, 82.54f, 39.29f, 82.4f, 39.13f, 82.24f, 38.98f,
    82.07f, 38.84f, 81.88f, 38.71f, 81.68f, 38.58f, 81.45f, 38.46f, 81.2f, 38.35f, 80.94f, 38.24f, 80.65f, 38.14f, 80.36f, 38.05f,
    80.05f, 37.97f, 79.73f, 37.9f, 79.4f, 37.85f, 79.05f, 37.81f, 78.68f, 37.78f, 78.3f, 37.76f, 77.91f, 37.75f, 77.52f, 37.75f,
    77.15f, 37.75f, 76.78f, 37.75f, 76.43f, 37.76f, 76.09f, 37.77f, 75.75f, 37.79f, 75.41f, 37.81f, 75.07f, 37.84f, 74.74f, 37.87f,
    74.4f, 37.9f, 74.06f, 37.93f
)
private val LOGO_RING_TOP = floatArrayOf(
    74.06f, 37.93f, 74.4f, 37.88f, 74.73f, 37.83f, 75.06f, 37.77f, 75.39f, 37.71f, 75.73f, 37.65f, 76.07f, 37.6f, 76.41f, 37.56f,
    76.76f, 37.52f, 77.13f, 37.48f, 77.51f, 37.45f, 77.89f, 37.42f, 78.28f, 37.39f, 78.67f, 37.38f, 79.06f, 37.37f, 79.43f, 37.37f,
    79.78f, 37.39f, 80.12f, 37.42f, 80.46f, 37.46f, 80.78f, 37.51f, 81.1f, 37.56f, 81.41f, 37.64f, 81.71f, 37.72f, 81.99f, 37.81f,
    82.26f, 37.92f, 82.52f, 38.05f, 82.77f, 38.19f, 83f, 38.35f, 83.22f, 38.52f, 83.42f, 38.69f, 83.61f, 38.88f, 83.79f, 39.07f,
    83.96f, 39.27f, 84.11f, 39.47f, 84.25f, 39.68f, 84.39f, 39.9f, 84.51f, 40.13f, 84.61f, 40.37f, 84.7f, 40.62f, 84.77f, 40.87f,
    84.83f, 41.13f, 84.86f, 41.39f, 84.88f, 41.67f, 84.89f, 41.95f, 84.88f, 42.23f, 84.85f, 42.52f, 84.8f, 42.81f, 84.74f, 43.1f,
    84.65f, 43.38f, 84.56f, 43.66f, 84.46f, 43.94f, 84.34f, 44.22f, 84.2f, 44.5f, 84.03f, 44.78f, 83.85f, 45.07f, 83.63f, 45.35f,
    83.38f, 45.62f, 83.1f, 45.89f, 82.8f, 46.14f, 82.48f, 46.39f, 82.14f, 46.63f, 81.77f, 46.88f, 81.39f, 47.13f, 80.98f, 47.38f,
    80.56f, 47.65f, 80.1f, 47.94f, 79.62f, 48.25f, 79.1f, 48.56f, 78.57f, 48.88f, 78.02f, 49.2f, 77.46f, 49.53f, 76.89f, 49.85f,
    76.33f, 50.17f, 75.77f, 50.48f, 75.21f, 50.77f, 74.66f, 51.06f, 74.1f, 51.35f, 73.51f, 51.65f, 72.89f, 51.97f, 72.23f, 52.33f,
    71.52f, 52.73f, 70.73f, 53.19f, 69.89f, 53.7f, 68.99f, 54.25f, 68.06f, 54.83f, 67.11f, 55.41f, 66.16f, 55.98f, 65.21f, 56.53f,
    64.29f, 57.04f, 63.38f, 57.51f, 62.47f, 57.97f, 61.57f, 58.4f, 60.67f, 58.83f, 59.76f, 59.24f, 58.86f, 59.65f, 57.96f, 60.06f,
    57.06f, 60.46f, 56.15f, 60.87f, 55.22f, 61.27f, 54.3f, 61.67f, 53.37f, 62.07f, 52.46f, 62.45f, 51.56f, 62.83f, 50.69f, 63.18f,
    49.84f, 63.53f, 49.03f, 63.86f, 48.25f, 64.17f, 47.5f, 64.47f, 46.76f, 64.76f, 46.03f, 65.04f, 45.3f, 65.31f, 44.56f, 65.57f,
    43.82f, 65.82f, 43.05f, 66.06f, 42.28f, 66.29f, 41.5f, 66.51f, 40.73f, 66.72f, 39.96f, 66.92f, 39.21f, 67.1f, 38.48f, 67.28f,
    37.79f, 67.44f, 37.13f, 67.6f, 36.48f, 67.74f, 35.87f, 67.86f, 35.26f, 67.98f, 34.68f, 68.09f, 34.1f, 68.19f, 33.53f, 68.28f,
    32.97f, 68.37f, 32.41f, 68.45f, 31.85f, 68.54f, 31.3f, 68.61f, 30.76f, 68.68f, 30.23f, 68.74f, 29.71f, 68.78f, 29.21f, 68.81f,
    28.72f, 68.82f, 28.24f, 68.81f, 27.78f, 68.79f, 27.32f, 68.76f, 26.87f, 68.71f, 26.45f, 68.64f, 26.04f, 68.56f, 25.65f, 68.45f,
    25.29f, 68.33f, 24.96f, 68.17f, 24.65f, 67.99f, 24.37f, 67.78f, 24.12f, 67.56f, 23.9f, 67.33f, 23.7f, 67.09f, 23.53f, 66.85f,
    23.37f, 66.62f, 23.24f, 66.38f, 23.13f, 66.13f, 23.05f, 65.87f, 22.99f, 65.62f, 22.96f, 65.36f, 22.94f, 65.1f, 22.94f, 64.84f,
    22.96f, 64.58f, 23.01f, 64.31f, 23.08f, 64.04f, 23.16f, 63.77f, 23.27f, 63.5f, 23.39f, 63.23f, 23.51f, 62.96f, 23.64f, 62.69f,
    23.77f, 62.43f, 23.9f, 62.16f, 24.05f, 61.89f, 24.21f, 61.62f, 24.38f, 61.34f, 24.55f, 61.08f, 24.71f, 60.82f, 24.87f, 60.57f,
    25.03f, 60.34f, 25.17f, 60.13f, 25.3f, 59.94f, 25.42f, 59.77f, 25.55f, 59.61f, 25.68f, 59.44f, 25.81f, 59.27f, 25.96f, 59.07f,
    26.14f, 58.85f, 26.33f, 58.59f, 26.55f, 58.3f, 26.79f, 57.98f, 27.04f, 57.66f, 27.28f, 57.33f, 27.53f, 57.02f, 27.76f, 56.73f,
    27.97f, 56.47f, 28.16f, 56.24f, 28.34f, 56.04f, 28.51f, 55.85f, 28.68f, 55.67f, 28.84f, 55.51f, 29f, 55.34f, 29.16f, 55.17f,
    29.32f, 54.99f, 29.32f, 54.99f, 29.17f, 55.18f, 29.02f, 55.36f, 28.87f, 55.54f, 28.73f, 55.72f, 28.58f, 55.91f, 28.43f, 56.11f,
    28.27f, 56.33f, 28.09f, 56.57f, 27.9f, 56.84f, 27.69f, 57.14f, 27.46f, 57.47f, 27.23f, 57.8f, 27f, 58.14f, 26.78f, 58.46f,
    26.57f, 58.77f, 26.39f, 59.04f, 26.23f, 59.27f, 26.09f, 59.48f, 25.96f, 59.66f, 25.85f, 59.83f, 25.74f, 60f, 25.63f, 60.17f,
    25.52f, 60.36f, 25.39f, 60.57f, 25.26f, 60.82f, 25.13f, 61.07f, 24.99f, 61.34f, 24.85f, 61.62f, 24.72f, 61.9f, 24.59f, 62.18f,
    24.48f, 62.45f, 24.38f, 62.71f, 24.28f, 62.98f, 24.19f, 63.26f, 24.1f, 63.52f, 24.03f, 63.78f, 23.97f, 64.03f, 23.93f, 64.26f,
    23.91f, 64.47f, 23.91f, 64.66f, 23.93f, 64.86f, 23.96f, 65.05f, 23.99f, 65.23f, 24.05f, 65.4f, 24.11f, 65.55f, 24.18f, 65.7f,
    24.27f, 65.84f, 24.38f, 65.98f, 24.51f, 66.14f, 24.66f, 66.3f, 24.82f, 66.46f, 25f, 66.61f, 25.18f, 66.75f, 25.38f, 66.88f,
    25.58f, 66.98f, 25.8f, 67.08f, 26.06f, 67.16f, 26.36f, 67.24f, 26.69f, 67.32f, 27.06f, 67.38f, 27.45f, 67.43f, 27.86f, 67.47f,
    28.29f, 67.5f, 28.72f, 67.51f, 29.17f, 67.52f, 29.63f, 67.5f, 30.12f, 67.48f, 30.62f, 67.44f, 31.15f, 67.39f, 31.68f, 67.33f,
    32.23f, 67.26f, 32.79f, 67.19f, 33.35f, 67.12f, 33.91f, 67.04f, 34.48f, 66.95f, 35.06f, 66.86f, 35.65f, 66.75f, 36.26f, 66.64f,
    36.88f, 66.51f, 37.54f, 66.36f, 38.23f, 66.2f, 38.95f, 66.03f, 39.69f, 65.85f, 40.44f, 65.65f, 41.21f, 65.44f, 41.97f, 65.22f,
    42.73f, 65f, 43.48f, 64.76f, 44.2f, 64.52f, 44.92f, 64.26f, 45.64f, 64f, 46.36f, 63.73f, 47.09f, 63.44f, 47.84f, 63.14f,
    48.62f, 62.83f, 49.42f, 62.5f, 50.27f, 62.16f, 51.14f, 61.8f, 52.03f, 61.43f, 52.94f, 61.05f, 53.86f, 60.65f, 54.78f, 60.26f,
    55.7f, 59.85f, 56.6f, 59.45f, 57.5f, 59.04f, 58.4f, 58.64f, 59.3f, 58.23f, 60.19f, 57.81f, 61.08f, 57.39f, 61.97f, 56.95f,
    62.86f, 56.5f, 63.74f, 56.03f, 64.64f, 55.52f, 65.56f, 54.97f, 66.49f, 54.39f, 67.43f, 53.8f, 68.35f, 53.21f, 69.24f, 52.65f,
    70.09f, 52.12f, 70.88f, 51.64f, 71.61f, 51.21f, 72.28f, 50.84f, 72.91f, 50.5f, 73.49f, 50.18f, 74.05f, 49.89f, 74.59f, 49.6f,
    75.13f, 49.3f, 75.67f, 49f, 76.22f, 48.67f, 76.77f, 48.34f, 77.32f, 48.01f, 77.85f, 47.68f, 78.37f, 47.36f, 78.87f, 47.04f,
    79.34f, 46.74f, 79.79f, 46.45f, 80.21f, 46.18f, 80.61f, 45.92f, 80.98f, 45.68f, 81.32f, 45.45f, 81.63f, 45.23f, 81.91f, 45.03f,
    82.15f, 44.83f, 82.36f, 44.63f, 82.54f, 44.43f, 82.69f, 44.23f, 82.83f, 44.03f, 82.95f, 43.83f, 83.06f, 43.62f, 83.16f, 43.41f,
    83.25f, 43.18f, 83.33f, 42.96f, 83.4f, 42.75f, 83.45f, 42.54f, 83.5f, 42.33f, 83.52f, 42.12f, 83.54f, 41.91f, 83.55f, 41.71f,
    83.55f, 41.52f, 83.54f, 41.33f, 83.51f, 41.16f, 83.48f, 40.99f, 83.44f, 40.82f, 83.38f, 40.65f, 83.31f, 40.48f, 83.23f, 40.31f,
    83.14f, 40.13f, 83.04f, 39.96f, 82.93f, 39.79f, 82.81f, 39.62f, 82.68f, 39.45f, 82.54f, 39.29f, 82.4f, 39.13f, 82.24f, 38.98f,
    82.07f, 38.84f, 81.88f, 38.71f, 81.68f, 38.58f, 81.45f, 38.46f, 81.2f, 38.35f, 80.94f, 38.24f, 80.65f, 38.14f, 80.36f, 38.05f,
    80.05f, 37.97f, 79.73f, 37.9f, 79.4f, 37.85f, 79.05f, 37.81f, 78.68f, 37.78f, 78.3f, 37.76f, 77.91f, 37.75f, 77.52f, 37.75f,
    77.15f, 37.75f, 76.78f, 37.75f, 76.43f, 37.76f, 76.09f, 37.77f, 75.75f, 37.79f, 75.41f, 37.81f, 75.07f, 37.84f, 74.74f, 37.87f,
    74.4f, 37.9f, 74.06f, 37.93f
)
private val LOGO_STAR = floatArrayOf(
    76.05f, 27.42f, 77.07f, 32.11f, 82.05f, 33.07f, 77.07f, 34.03f, 76.05f, 38.72f, 75.03f, 34.03f, 70.04f, 33.07f, 75.03f, 32.11f
)
private val LOGO_SQUARES = floatArrayOf(49.92f, 72.41f, 55.15f, 72.41f, 49.92f, 77.21f, 55.15f, 77.21f)
private const val LOGO_SQUARE_SIZE = 3.36f
private const val LOGO_SQUARE_RADIUS = 0.78f

/**
 * The Maths Launcher logo: a faceted M in purple and silver-white, an orbital ring,
 * a sparkle, and the four-square launcher mark underneath.
 *
 * rounded = true draws its own rounded plate and rim (for the settings header).
 * rounded = false is a full square, for icon views that clip it themselves.
 */
class LogoMark(private val rounded: Boolean = false) : Drawable() {

    private val plate = shaded(LinearGradient(0f, 0f, 108f, 108f,
            intArrayOf(0xFF3A1D96.toInt(), 0xFF120A30.toInt(), 0xFF06030F.toInt(), 0xFF0B0620.toInt(), 0xFF34198A.toInt()),
            floatArrayOf(0f, 0.22f, 0.5f, 0.78f, 1f),
            Shader.TileMode.CLAMP))
    private val rim = rimPaint(LinearGradient(0f, 0f, 108f, 108f,
            intArrayOf(0xFFC4B0FF.toInt(), 0xFF6A35F0.toInt(), 0xFF4A22C8.toInt()),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP))
    private val band = flat(0x0DFFFFFF.toInt())
    private val leftLeg = shaded(LinearGradient(35.93f, 40.88f, 32.32f, 65.5f,
            intArrayOf(0xFF4316D8.toInt(), 0xFF9A78FB.toInt()),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP))
    private val diagonal = shaded(LinearGradient(36.53f, 37.57f, 56.35f, 57.21f,
            intArrayOf(0xFFBBA6FF.toInt(), 0xFF7A3CFF.toInt(), 0xFF5A1EF5.toInt(), 0xFF4710E8.toInt()),
            floatArrayOf(0f, 0.3f, 0.65f, 1f),
            Shader.TileMode.CLAMP))
    private val silver = shaded(LinearGradient(70.16f, 37.87f, 55.75f, 51.69f,
            intArrayOf(0xFFFBFAFF.toInt(), 0xFFB9ACEF.toInt()),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP))
    private val rightLeg = shaded(LinearGradient(67.76f, 50.49f, 73.76f, 71.51f,
            intArrayOf(0xFF9D90DD.toInt(), 0xFFD3CDF7.toInt()),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP))
    private val ringBase = shaded(LinearGradient(22.71f, 66.7f, 84.87f, 38.47f,
            intArrayOf(0xFF4A18D8.toInt(), 0xFF6A32F0.toInt(), 0xFF8E66FA.toInt()),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP))
    private val ringTop = shaded(LinearGradient(22.71f, 66.7f, 84.87f, 38.47f,
            intArrayOf(0xFF8052F5.toInt(), 0xFFAC8FFF.toInt(), 0xFFD3C3FF.toInt(), 0xFFF1EAFF.toInt(), 0xFFE4D9FF.toInt()),
            floatArrayOf(0f, 0.35f, 0.65f, 0.9f, 1f),
            Shader.TileMode.CLAMP))
    private val star = flat(0xFFFFFFFF.toInt())
    private val squares = flat(0xFF7B50F2.toInt())

    private val pLeftLeg = polygon(LOGO_LEFT_LEG)
    private val pDiagonal = polygon(LOGO_DIAGONAL)
    private val pSilver = polygon(LOGO_SILVER)
    private val pRightLeg = polygon(LOGO_RIGHT_LEG)
    private val pRingBase = smooth(LOGO_RING_BASE)
    private val pRingTop = smooth(LOGO_RING_TOP)
    private val pStar = polygon(LOGO_STAR)
    private val pBandA = polygon(floatArrayOf(0f, 40f, 40f, 0f, 62f, 0f, 0f, 62f))
    private val pBandB = polygon(floatArrayOf(108f, 48f, 48f, 108f, 70f, 108f, 108f, 70f))
    private val rect = RectF()

    private fun shaded(s: Shader): Paint {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = s
        return p
    }

    private fun flat(c: Int): Paint {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = c
        return p
    }

    private fun rimPaint(s: Shader): Paint {
        val p = shaded(s)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.6f
        return p
    }

    private fun polygon(a: FloatArray): Path {
        val path = Path()
        path.moveTo(a[0], a[1])
        var i = 2
        while (i < a.size) {
            path.lineTo(a[i], a[i + 1])
            i += 2
        }
        path.close()
        return path
    }

    /** Same rounding as the icon files: curves through the points, midpoint to midpoint */
    private fun smooth(a: FloatArray): Path {
        val n = a.size / 2
        val path = Path()
        path.moveTo((a[0] + a[2]) / 2f, (a[1] + a[3]) / 2f)
        for (i in 1..n) {
            val p = i % n
            val q = (i + 1) % n
            path.quadTo(
                a[p * 2], a[p * 2 + 1],
                (a[p * 2] + a[q * 2]) / 2f, (a[p * 2 + 1] + a[q * 2 + 1]) / 2f
            )
        }
        path.close()
        return path
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.isEmpty) return
        val size = minOf(b.width(), b.height()).toFloat()
        canvas.save()
        canvas.translate(b.exactCenterX() - size / 2f, b.exactCenterY() - size / 2f)
        canvas.scale(size / 108f, size / 108f)

        if (rounded) {
            rect.set(0f, 0f, 108f, 108f)
            canvas.drawRoundRect(rect, 24.3f, 24.3f, plate)
        } else {
            canvas.drawRect(0f, 0f, 108f, 108f, plate)
        }
        canvas.drawPath(pBandA, band)
        canvas.drawPath(pBandB, band)

        canvas.drawPath(pLeftLeg, leftLeg)
        canvas.drawPath(pDiagonal, diagonal)
        canvas.drawPath(pSilver, silver)
        canvas.drawPath(pRightLeg, rightLeg)
        canvas.drawPath(pRingBase, ringBase)
        canvas.drawPath(pRingTop, ringTop)
        canvas.drawPath(pStar, star)

        var i = 0
        while (i < LOGO_SQUARES.size) {
            rect.set(LOGO_SQUARES[i], LOGO_SQUARES[i + 1],
                LOGO_SQUARES[i] + LOGO_SQUARE_SIZE, LOGO_SQUARES[i + 1] + LOGO_SQUARE_SIZE)
            canvas.drawRoundRect(rect, LOGO_SQUARE_RADIUS, LOGO_SQUARE_RADIUS, squares)
            i += 2
        }

        if (rounded) {
            rect.set(0.8f, 0.8f, 107.2f, 107.2f)
            canvas.drawRoundRect(rect, 23.5f, 23.5f, rim)
        }
        canvas.restore()
    }

    // Every ImageView gets its own copy, so two views never fight over the bounds
    override fun getConstantState(): Drawable.ConstantState? {
        val keep = rounded
        return object : Drawable.ConstantState() {
            override fun newDrawable(): Drawable = LogoMark(keep)
            override fun getChangingConfigurations(): Int = 0
        }
    }

    override fun setAlpha(alpha: Int) {}

    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/** The magnifier in the home search bar. Same round stroke as the other drawn icons. */
class SearchGlyph(private val color: Int) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.color = color
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.isEmpty) return
        val s = minOf(b.width(), b.height()) / 24f
        p.strokeWidth = 2.1f * s
        canvas.save()
        canvas.translate(b.exactCenterX() - 12f * s, b.exactCenterY() - 12f * s)
        canvas.drawCircle(10.5f * s, 10.5f * s, 6.5f * s, p)
        canvas.drawLine(15.4f * s, 15.4f * s, 20.2f * s, 20.2f * s, p)
        canvas.restore()
    }

    override fun setAlpha(alpha: Int) {}

    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
