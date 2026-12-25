package biweekly.util;

import static biweekly.util.TestUtils.date;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.DateTimeException;
import java.time.Duration;
import java.util.Date;

import org.junit.jupiter.api.Test;

/*
 Copyright (c) 2013-2026, Michael Angstadt
 All rights reserved.

 Redistribution and use in source and binary forms, with or without
 modification, are permitted provided that the following conditions are met: 

 1. Redistributions of source code must retain the above copyright notice, this
 list of conditions and the following disclaimer. 
 2. Redistributions in binary form must reproduce the above copyright notice,
 this list of conditions and the following disclaimer in the documentation
 and/or other materials provided with the distribution. 

 THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

/**
 * @author Michael Angstadt
 */
class ICalDurationTest {
	void parse_invalid() {
		assertThrows(NullPointerException.class, () -> ICalDuration.parse(null));
		assertThrows(DateTimeException.class, () -> ICalDuration.parse(""));
		assertThrows(DateTimeException.class, () -> ICalDuration.parse("P"));
		assertThrows(DateTimeException.class, () -> ICalDuration.parse("PT"));
		assertThrows(DateTimeException.class, () -> ICalDuration.parse("T"));
		assertThrows(DateTimeException.class, () -> ICalDuration.parse("foo"));
	}

	@Test
	void parse_weeks() {
		assertThrows(DateTimeException.class, () -> Duration.parse("P1W")); //java.time.Duration doesn't support weeks
		
		ICalDuration duration = ICalDuration.parse("P1W");
		assertEquals(1, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ZERO, duration.getTime());
		assertEquals(Duration.ofDays(7), duration.toDuration());
		assertEquals("P1W", duration.toString());

		duration = ICalDuration.parse("-P1W");
		assertEquals(-1, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ZERO, duration.getTime());
		assertEquals(Duration.ofDays(-7), duration.toDuration());
		assertEquals("-P1W", duration.toString());
	}

	@Test
	void parse_weeks_with_other_values() {
		assertThrows(DateTimeException.class, () -> ICalDuration.parse("P1W1D"));
	}

	@Test
	void parse_days() {
		ICalDuration duration = ICalDuration.parse("P1D");
		assertEquals(0, duration.getWeeks());
		assertEquals(1, duration.getDays());
		assertEquals(Duration.ZERO, duration.getTime());
		assertEquals(Duration.ofDays(1), duration.toDuration());
		assertEquals("P1D", duration.toString());

		duration = ICalDuration.parse("-P1D");
		assertEquals(0, duration.getWeeks());
		assertEquals(-1, duration.getDays());
		assertEquals(Duration.ZERO, duration.getTime());
		assertEquals(Duration.ofDays(-1), duration.toDuration());
		assertEquals("-P1D", duration.toString());

		duration = ICalDuration.parse("P1DT1H1M1S");
		assertEquals(0, duration.getWeeks());
		assertEquals(1, duration.getDays());
		assertEquals(Duration.ofHours(1).plusMinutes(1).plusSeconds(1), duration.getTime());
		assertEquals(Duration.ofHours(25).plusMinutes(1).plusSeconds(1), duration.toDuration());
		assertEquals("P1DT1H1M1S", duration.toString());

		duration = ICalDuration.parse("-P1DT1H1M1S");
		assertEquals(0, duration.getWeeks());
		assertEquals(-1, duration.getDays());
		assertEquals(Duration.ofHours(1).plusMinutes(1).plusSeconds(1).negated(), duration.getTime());
		assertEquals(Duration.ofHours(25).plusMinutes(1).plusSeconds(1).negated(), duration.toDuration());
		assertEquals("-P1DT1H1M1S", duration.toString());
	}

	@Test
	void parse_time_only() {
		ICalDuration duration = ICalDuration.parse("PT1H1M1S");
		assertEquals(0, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ofHours(1).plusMinutes(1).plusSeconds(1), duration.getTime());
		assertEquals(Duration.ofHours(1).plusMinutes(1).plusSeconds(1), duration.toDuration());
		assertEquals("PT1H1M1S", duration.toString());

		duration = ICalDuration.parse("-PT1H1M1S");
		assertEquals(0, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ofHours(1).plusMinutes(1).plusSeconds(1).negated(), duration.getTime());
		assertEquals(Duration.ofHours(1).plusMinutes(1).plusSeconds(1).negated(), duration.toDuration());
		assertEquals("-PT1H1M1S", duration.toString());

		duration = ICalDuration.parse("PT25H");
		assertEquals(0, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ofHours(25), duration.getTime());
		assertEquals(Duration.ofHours(25), duration.toDuration());
		assertEquals("PT25H", duration.toString());

		duration = ICalDuration.parse("-PT25H");
		assertEquals(0, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ofHours(-25), duration.getTime());
		assertEquals(Duration.ofHours(-25), duration.toDuration());
		assertEquals("-PT25H", duration.toString());
	}

	@Test
	void ofWeeks() {
		assertEquals("PT168H", Duration.ofDays(7).toString());  //java.time.Duration doesn't support weeks
		
		ICalDuration duration = ICalDuration.ofWeeks(1);
		assertEquals(1, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ZERO, duration.getTime());
		assertEquals(Duration.ofDays(7), duration.toDuration());
		assertEquals("P1W", duration.toString());

		duration = ICalDuration.ofWeeks(-1);
		assertEquals(-1, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ZERO, duration.getTime());
		assertEquals(Duration.ofDays(-7), duration.toDuration());
		assertEquals("-P1W", duration.toString());

		duration = ICalDuration.ofWeeks(0);
		assertEquals(0, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ZERO, duration.getTime());
		assertEquals(Duration.ZERO, duration.toDuration());
		assertEquals("PT0S", duration.toString());
	}

	@Test
	void ofDaysWithTime() {
		assertEquals("PT25H", Duration.ofDays(1).plusHours(1).toString()); //java.time.Duration doesn't output days

		ICalDuration duration = ICalDuration.ofDaysWithTime(Duration.ofDays(1).plusHours(1));
		assertEquals(0, duration.getWeeks());
		assertEquals(1, duration.getDays());
		assertEquals(Duration.ofHours(1), duration.getTime());
		assertEquals(Duration.ofHours(25), duration.toDuration());
		assertEquals("P1DT1H", duration.toString());

		duration = ICalDuration.ofDaysWithTime(Duration.ofDays(1).plusHours(1).negated());
		assertEquals(0, duration.getWeeks());
		assertEquals(-1, duration.getDays());
		assertEquals(Duration.ofHours(-1), duration.getTime());
		assertEquals(Duration.ofHours(-25), duration.toDuration());
		assertEquals("-P1DT1H", duration.toString());

		duration = ICalDuration.ofDaysWithTime(Duration.ofHours(1));
		assertEquals(0, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ofHours(1), duration.getTime());
		assertEquals(Duration.ofHours(1), duration.toDuration());
		assertEquals("PT1H", duration.toString());

		duration = ICalDuration.ofDaysWithTime(Duration.ofHours(-1));
		assertEquals(0, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ofHours(-1), duration.getTime());
		assertEquals(Duration.ofHours(-1), duration.toDuration());
		assertEquals("-PT1H", duration.toString());

		duration = ICalDuration.ofDaysWithTime(Duration.ZERO);
		assertEquals(0, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ZERO, duration.getTime());
		assertEquals(Duration.ZERO, duration.toDuration());
		assertEquals("PT0S", duration.toString());

		assertThrows(NullPointerException.class, () -> ICalDuration.ofDaysWithTime(null));
	}

	@Test
	void ofTime() {
		ICalDuration duration = ICalDuration.ofTime(Duration.ofDays(1));
		assertEquals(0, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ofHours(24), duration.getTime());
		assertEquals(Duration.ofHours(24), duration.toDuration());
		assertEquals("PT24H", duration.toString());

		duration = ICalDuration.ofTime(Duration.ofDays(-1));
		assertEquals(0, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ofHours(-24), duration.getTime());
		assertEquals(Duration.ofHours(-24), duration.toDuration());
		assertEquals("-PT24H", duration.toString());

		duration = ICalDuration.ofTime(Duration.ZERO);
		assertEquals(0, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ZERO, duration.getTime());
		assertEquals(Duration.ZERO, duration.toDuration());
		assertEquals("PT0S", duration.toString());

		assertThrows(NullPointerException.class, () -> ICalDuration.ofTime(null));
	}

	@Test
	void ofTimeOrNull() {
		ICalDuration duration = ICalDuration.ofTimeOrNull(Duration.ofHours(1));
		assertEquals(0, duration.getWeeks());
		assertEquals(0, duration.getDays());
		assertEquals(Duration.ofHours(1), duration.getTime());
		assertEquals(Duration.ofHours(1), duration.toDuration());
		assertEquals("PT1H", duration.toString());

		duration = ICalDuration.ofTimeOrNull(null);
		assertNull(duration);
	}

	@Test
	void include_zero_minutes() {
		Duration javaDuration = Duration.parse("PT1H1S");
		assertEquals("PT1H1S", javaDuration.toString());

		ICalDuration duration = ICalDuration.ofTime(javaDuration);
		assertEquals("PT1H0M1S", duration.toString());
	}

	@Test
	void equals_hash() {
		ICalDuration a = ICalDuration.ofDaysWithTime(Duration.ofDays(7));
		ICalDuration b = ICalDuration.ofTime(Duration.ofDays(7));
		assertNotEquals(a, b);
		assertNotEquals(a.hashCode(), b.hashCode());
		assertEquals(a.toDuration(), b.toDuration());
	}

	@Test
	void add() {
		Date start = date(2026, 12, 1);
		Date expected = date(2026, 12, 8);
		Date actual = ICalDuration.ofWeeks(1).add(start);
		assertEquals(expected, actual);
	}

	@Test
	void add_negative() {
		Date start = date(2026, 12, 1);
		Date expected = date(2026, 11, 24);
		Date actual = ICalDuration.ofWeeks(-1).add(start);
		assertEquals(expected, actual);
	}
}
