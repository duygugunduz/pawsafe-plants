package com.pawsafe.plants

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pawsafe.plants.ml.ParityCheck
import com.pawsafe.plants.ml.PlantClassifier
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Telefondaki sonuçların Python'daki referanslarla (expected.json) karşılaştırması. */
@RunWith(AndroidJUnit4::class)
class ParityTest {
    @Test
    fun telefonPythonEslesmesi() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val classifier = PlantClassifier(context)
        val rapor = ParityCheck.run(context, classifier)
        classifier.close()
        Log.i("PawSafeParity", rapor)
        assertTrue(rapor, "En büyük olasılık farkı" in rapor)
    }
}
