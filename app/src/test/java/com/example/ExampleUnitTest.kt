package com.example

import com.example.audio.ArcadeSoundEngine
import com.example.audio.SoundCue
import com.example.domain.ByteMood
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Local JVM unit tests for core CodeHop logic and synthetic arcade sound synthesis.
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun arcadeSynth_generatesNonEmptyPcmForAllByteMoods() {
    ByteMood.entries.forEach { mood ->
      val tapSamples = ArcadeSoundEngine.synthesizeMood(mood = mood, isTap = true, comboStep = 0)
      val answerSamples = ArcadeSoundEngine.synthesizeMood(mood = mood, isTap = false, comboStep = 3)
      assertTrue("Expected tap PCM samples for $mood", tapSamples.isNotEmpty())
      assertTrue("Expected answer PCM samples for $mood", answerSamples.isNotEmpty())
      assertTrue("Expected audible amplitude for $mood", tapSamples.any { it != 0.toShort() })
    }
  }

  @Test
  fun arcadeSynth_generatesNonEmptyPcmForAllSoundCues() {
    SoundCue.entries.forEach { cue ->
      val samples = ArcadeSoundEngine.synthesize(cue = cue, comboStep = 2)
      assertTrue("Expected PCM samples for $cue", samples.isNotEmpty())
      assertTrue("Expected audible amplitude for $cue", samples.any { it != 0.toShort() })
    }
  }
}
