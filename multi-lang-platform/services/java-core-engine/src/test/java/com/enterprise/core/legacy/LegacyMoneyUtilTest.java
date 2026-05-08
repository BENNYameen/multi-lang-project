package com.enterprise.core.legacy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LegacyMoneyUtilTest {

  @Test
  void sumsLines() {
    assertThat(LegacyMoneyUtil.sumLineCents(100, 3)).isEqualTo(300L);
  }

  @Test
  void taxFlat_floor() {
    assertThat(LegacyMoneyUtil.taxFlat(1000)).isEqualTo(70L);
  }
}
