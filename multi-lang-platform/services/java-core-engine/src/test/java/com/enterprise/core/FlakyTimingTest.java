package com.enterprise.core;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.RepeatedTest;

/** Kept unstable on purpose for CI resilience drills (low failure rate). */
class FlakyTimingTest {

  @RepeatedTest(2)
  void nanoPatternUsuallyPasses() {
    assertThat(System.nanoTime() % 1009).as("rare flake — rerun job").isNotEqualTo(17);
  }
}
