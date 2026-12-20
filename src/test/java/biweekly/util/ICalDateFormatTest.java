package biweekly.util;

import static biweekly.util.TestUtils.buildTimezone;
import static biweekly.util.TestUtils.date;
import static biweekly.util.TestUtils.utc;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

/*
 Copyright (c) 2013-2024, Michael Angstadt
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
class ICalDateFormatTest {
	@RegisterExtension
	public static final DefaultTimezoneRule tzRule = new DefaultTimezoneRule(1, 0);

	@Test
	void format() {
		Date datetime = date(2006, 1, 2, 10, 20, 30);

		assertEquals("20060102", ICalDateFormat.DATE_BASIC.format(datetime));
		assertEquals("2006-01-02", ICalDateFormat.DATE_EXTENDED.format(datetime));
		assertEquals("20060102T102030+0100", ICalDateFormat.DATE_TIME_BASIC.format(datetime));
		assertEquals("2006-01-02T10:20:30+01:00", ICalDateFormat.DATE_TIME_EXTENDED.format(datetime));
		assertEquals("20060102T102030", ICalDateFormat.DATE_TIME_BASIC_WITHOUT_TZ.format(datetime));
		assertEquals("2006-01-02T10:20:30", ICalDateFormat.DATE_TIME_EXTENDED_WITHOUT_TZ.format(datetime));
		assertEquals("20060102T092030Z", ICalDateFormat.UTC_TIME_BASIC.format(datetime));
		assertEquals("2006-01-02T09:20:30Z", ICalDateFormat.UTC_TIME_EXTENDED.format(datetime));
	}

	@Test
	void format_timezone() {
		TimeZone timezone = buildTimezone(-2, 0);

		Date datetime = date(2006, 1, 2, 10, 20, 30);

		assertEquals("20060102T072030-0200", ICalDateFormat.DATE_TIME_BASIC.format(datetime, timezone));
	}

	@Test
	void format_different_locales() {
		Date date = date(2020, 10, 28, 12, 0, 0);

		Locale defaultLocale = Locale.getDefault();
		try {
			for (Locale locale : Locale.getAvailableLocales()) {
				Locale.setDefault(locale);
				assertLocale(locale, ICalDateFormat.DATE_BASIC, date, "20201028");
				assertLocale(locale, ICalDateFormat.DATE_EXTENDED, date, "2020-10-28");
				assertLocale(locale, ICalDateFormat.DATE_TIME_BASIC, date, "20201028T120000+0100");
				assertLocale(locale, ICalDateFormat.DATE_TIME_BASIC_WITHOUT_TZ, date, "20201028T120000");
				assertLocale(locale, ICalDateFormat.DATE_TIME_EXTENDED, date, "2020-10-28T12:00:00+01:00");
				assertLocale(locale, ICalDateFormat.DATE_TIME_EXTENDED_WITHOUT_TZ, date, "2020-10-28T12:00:00");
				assertLocale(locale, ICalDateFormat.UTC_TIME_BASIC, date, "20201028T110000Z");
				assertLocale(locale, ICalDateFormat.UTC_TIME_EXTENDED, date, "2020-10-28T11:00:00Z");
			}
		} finally {
			Locale.setDefault(defaultLocale);
		}
	}

	private static void assertLocale(Locale locale, ICalDateFormat df, Date date, String expected) {
		String actual = df.format(date);
		assertEquals(expected, actual, () -> "Test failed for " + df.name() + " with locale \"" + locale + "\".");
	}

	@Test
	void parseWithNonGregorianDefaultCalendar() {
		Locale original = Locale.getDefault(Locale.Category.FORMAT);
		try {
			Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag("th-TH-u-ca-buddhist"));

			Date expected = Date.from(java.time.Instant.parse("2024-02-29T07:01:30Z"));
			assertEquals(expected, ICalDateFormat.parse("20240229T070130Z"));
			assertEquals(expected, ICalDateFormat.parse("2024-02-29T10:01:30+03:00"));
			assertEquals(expected, DateTimeComponents.parse("20240229T070130Z").toDate());
			assertEquals(2024, new DateTimeComponents(expected, TimeZone.getTimeZone("UTC")).getYear());
		} finally {
			Locale.setDefault(Locale.Category.FORMAT, original);
		}
	}

	@Test
	void parse() {
		Date date = date(2012, 7, 1);
		Date datetime = date(2012, 7, 1, 8, 1, 30);

		//basic, date
		assertEquals(date, ICalDateFormat.parse("20120701"));

		//extended, date
		assertEquals(date, ICalDateFormat.parse("2012-07-01"));

		//basic, datetime, GMT
		assertEquals(datetime, ICalDateFormat.parse("20120701T070130Z"));

		//extended, datetime, GMT
		assertEquals(datetime, ICalDateFormat.parse("2012-07-01T07:01:30Z"));

		//basic, datetime, timezone
		assertEquals(datetime, ICalDateFormat.parse("20120701T100130+0300"));
		assertEquals(datetime, ICalDateFormat.parse("20120701T100130+03"));
		assertEquals(datetime, ICalDateFormat.parse("20120701T040130-0300"));

		//extended, datetime, timezone
		assertEquals(datetime, ICalDateFormat.parse("2012-07-01T10:01:30+03:00"));

		//basic, datetime (should use local timezone)
		assertEquals(datetime, ICalDateFormat.parse("20120701T080130"));

		//extended, datetime (should use local timezone)
		assertEquals(datetime, ICalDateFormat.parse("2012-07-01T08:01:30"));

		//with milliseconds
		Calendar c = Calendar.getInstance();
		c.setTime(datetime);
		c.set(Calendar.MILLISECOND, 100);
		assertEquals(c.getTime(), ICalDateFormat.parse("20120701T070130.1Z"));
		c.set(Calendar.MILLISECOND, 124);
		assertEquals(c.getTime(), ICalDateFormat.parse("20120701T070130.1239Z")); //round

		//ignore timezone if there is an offset in the string
		assertEquals(datetime, ICalDateFormat.parse("20120701T100130+0300", TimeZone.getTimeZone("Europe/Paris")));
	}

	@Test
	void parse_timezone() {
		TimeZone timezone = buildTimezone(-2, 0);

		Date expected = utc(2012, 7, 1, 8, 1, 30);

		Date actual = ICalDateFormat.parse("20120701T060130", timezone);
		assertEquals(actual, expected);

		//timezone in date string takes presidence
		actual = ICalDateFormat.parse("20120701T080130Z", timezone);
		assertEquals(actual, expected);
	}

	@Test
	void parse_invalid() {
		assertThrows(IllegalArgumentException.class, () -> ICalDateFormat.parse("invalid"));
	}

	@Test
	void dateHasTime() {
		assertFalse(ICalDateFormat.dateHasTime("20130601"));
		assertTrue(ICalDateFormat.dateHasTime("20130601T120000"));
	}

	@Test
	void dateHasTimezone() {
		assertFalse(ICalDateFormat.dateHasTimezone("20130601T120000"));
		assertTrue(ICalDateFormat.dateHasTimezone("20130601T120000Z"));
		assertTrue(ICalDateFormat.dateHasTimezone("20130601T120000+0100"));
		assertTrue(ICalDateFormat.dateHasTimezone("20130601T120000-0100"));
		assertTrue(ICalDateFormat.dateHasTimezone("2013-06-01T12:00:00+01:00"));
		assertTrue(ICalDateFormat.dateHasTimezone("2013-06-01T12:00:00-01:00"));
	}

	@Test
	void parseTimezoneId() {
		TimeZone tz = ICalDateFormat.parseTimeZoneId("America/New_York");
		assertEquals("America/New_York", tz.getID());

		tz = ICalDateFormat.parseTimeZoneId("GMT");
		assertEquals("GMT", tz.getID());

		tz = ICalDateFormat.parseTimeZoneId("Bogus/Timezone");
		assertNull(tz);
	}
}
