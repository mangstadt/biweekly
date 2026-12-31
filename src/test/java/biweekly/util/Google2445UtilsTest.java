package biweekly.util;

import static biweekly.util.TestUtils.date;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import org.junit.jupiter.api.Test;

import biweekly.Biweekly;
import biweekly.component.VEvent;
import biweekly.property.ExceptionDates;
import biweekly.property.ExceptionRule;
import biweekly.property.RecurrenceDates;
import biweekly.util.com.google.ical.compat.javautil.DateIteratorFactory;
import biweekly.util.com.google.ical.iter.RecurrenceIterable;
import biweekly.util.com.google.ical.values.DateTimeValueImpl;
import biweekly.util.com.google.ical.values.DateValue;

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
class Google2445UtilsTest {
	@Test
	void getDateIterator_empty() {
		VEvent event = new VEvent();

		List<Date> expectedList = Arrays.asList();
		assertIteratorEquals(expectedList, Google2445Utils.getDateIterator(event, TimeZone.getTimeZone("UTC")));
	}

	@Test
	void getDateIterator_start_date_only() {
		VEvent event = new VEvent();
		event.setDateStart(date(2016, 3, 25, 14, 0, 0));

		//@formatter:off
		List<Date> expectedList = Arrays.asList(
			date(2016, 3, 25, 14, 0, 0)
		);
		//@formatter:on

		assertIteratorEquals(expectedList, Google2445Utils.getDateIterator(event, TimeZone.getTimeZone("UTC")));
	}

	@Test
	void getDateIterator_start_date_has_no_time() {
		VEvent event = new VEvent();

		event.setDateStart(date(2016, 3, 25), false);
		event.setRecurrenceRule(new Recurrence.Builder(Frequency.DAILY).count(3).build());

		//@formatter:off
		List<Date> expectedList = Arrays.asList(
			date(2016, 3, 25, 0, 0, 0),
			date(2016, 3, 26, 0, 0, 0),
			date(2016, 3, 27, 0, 0, 0)
		);
		//@formatter:on

		assertIteratorEquals(expectedList, Google2445Utils.getDateIterator(event, null));
	}

	@Test
	void getDateIterator_start_date_and_until_have_no_time() {
		//@formatter:off
		String ical =
		"BEGIN:VCALENDAR\r\n" +
		"VERSION:2.0\r\n" +
		"BEGIN:VEVENT\r\n" +
		"DTSTART;VALUE=DATE:20160324\r\n" +
		"RRULE:FREQ=DAILY;UNTIL=20160327\r\n" +
		"END:VEVENT\r\n" +
		"END:VCALENDAR\r\n";
		//@formatter:on

		TimeZone original = TimeZone.getDefault();
		try {
			for (String tzid : Arrays.asList("America/Los_Angeles", "America/St_Johns", "UTC", "Europe/Paris", "Asia/Beirut", "Pacific/Auckland")) {
				TimeZone.setDefault(TimeZone.getTimeZone(tzid));
				VEvent event = Biweekly.parse(ical).first().getEvents().get(0);

				//@formatter:off
				List<Date> expectedList = Arrays.asList(
					date(2016, 3, 24),
					date(2016, 3, 25),
					date(2016, 3, 26),
					date(2016, 3, 27)
				);
				//@formatter:on

				assertIteratorEquals(expectedList, Google2445Utils.getDateIterator(event, null));
			}
		} finally {
			TimeZone.setDefault(original);
		}
	}

	@Test
	void getDateIterator_exrule_until_has_no_time() {
		TimeZone original = TimeZone.getDefault();
		try {
			for (String tzid : Arrays.asList("America/Los_Angeles", "UTC", "Pacific/Auckland")) {
				TimeZone.setDefault(TimeZone.getTimeZone(tzid));

				VEvent event = new VEvent();
				event.setDateStart(date(2016, 3, 11), false);
				event.setRecurrenceRule(new Recurrence.Builder(Frequency.DAILY).count(5).build());
				event.addProperty(new ExceptionRule(new Recurrence.Builder(Frequency.DAILY).interval(3).until(date(2016, 3, 14), false).build()));

				//@formatter:off
				List<Date> expectedList = Arrays.asList(
					date(2016, 3, 12),
					date(2016, 3, 13),
					date(2016, 3, 15)
				);
				//@formatter:on

				assertIteratorEquals(expectedList, Google2445Utils.getDateIterator(event, null));
			}
		} finally {
			TimeZone.setDefault(original);
		}
	}

	@Test
	void createRecurrenceIterable_start_date_and_until_have_no_time() {
		TimeZone original = TimeZone.getDefault();
		try {
			for (String tzid : Arrays.asList("America/Los_Angeles", "UTC", "Pacific/Auckland")) {
				TimeZone.setDefault(TimeZone.getTimeZone(tzid));

				ICalDate start = new ICalDate(date(2016, 3, 4), false);
				Recurrence recurrence = new Recurrence.Builder(Frequency.WEEKLY).until(date(2016, 3, 18), false).build();
				RecurrenceIterable iterable = Google2445Utils.createRecurrenceIterable(recurrence, start, TimeZone.getDefault());

				//@formatter:off
				List<Date> expectedList = Arrays.asList(
					date(2016, 3, 4),
					date(2016, 3, 11),
					date(2016, 3, 18)
				);
				//@formatter:on

				assertIteratorEquals(expectedList, DateIteratorFactory.createDateIterator(iterable.iterator()));
			}
		} finally {
			TimeZone.setDefault(original);
		}
	}

	@Test
	void getDateIterator() {
		TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles");

		VEvent event = new VEvent();

		event.setDateStart(date(2016, 3, 25, 14, 0, 0, tz));

		event.setRecurrenceRule(new Recurrence.Builder(Frequency.DAILY).count(10).build());

		RecurrenceDates rdate = new RecurrenceDates();
		rdate.getDates().add(new ICalDate(date(2016, 3, 26, 20, 0, 0, tz)));
		rdate.getDates().add(new ICalDate(date(2016, 3, 27, 20, 0, 0, tz)));
		event.addRecurrenceDates(rdate);

		ExceptionDates exdate = new ExceptionDates();
		exdate.getValues().add(new ICalDate(date(2016, 3, 27, 14, 0, 0, tz)));
		event.addExceptionDates(exdate);

		ExceptionRule exrule = new ExceptionRule(new Recurrence.Builder(Frequency.WEEKLY).count(2).build());
		event.addProperty(exrule);

		//@formatter:off
		List<Date> expectedList = Arrays.asList(
			date(2016, 3, 26, 14, 0, 0, tz),
			date(2016, 3, 26, 20, 0, 0, tz),
			date(2016, 3, 27, 20, 0, 0, tz),
			date(2016, 3, 28, 14, 0, 0, tz),
			date(2016, 3, 29, 14, 0, 0, tz),
			date(2016, 3, 30, 14, 0, 0, tz),
			date(2016, 3, 31, 14, 0, 0, tz),
			date(2016, 4, 2, 14, 0, 0, tz),
			date(2016, 4, 3, 14, 0, 0, tz)
		);
		//@formatter:on

		assertIteratorEquals(expectedList, Google2445Utils.getDateIterator(event, TimeZone.getTimeZone("UTC")));
	}

	@Test
	void getDateIterator_non_gregorian_default_calendar() {
		Locale original = Locale.getDefault(Locale.Category.FORMAT);
		try {
			Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag("th-TH-u-ca-buddhist"));

			VEvent event = new VEvent();
			event.setDateStart(Date.from(Instant.parse("2016-03-25T14:00:00Z")));
			event.setRecurrenceRule(new Recurrence.Builder(Frequency.DAILY).count(3).build());

			//@formatter:off
			List<Date> expectedList = Arrays.asList(
				Date.from(Instant.parse("2016-03-25T14:00:00Z")),
				Date.from(Instant.parse("2016-03-26T14:00:00Z")),
				Date.from(Instant.parse("2016-03-27T14:00:00Z"))
			);
			//@formatter:on
			assertIteratorEquals(expectedList, Google2445Utils.getDateIterator(event, TimeZone.getTimeZone("UTC")));

			Date until = Date.from(LocalDate.of(2016, 3, 27).atStartOfDay(ZoneId.systemDefault()).toInstant());
			event.setRecurrenceRule(new Recurrence.Builder(Frequency.DAILY).until(until, false).build());
			assertIteratorEquals(expectedList.subList(0, 2), Google2445Utils.getDateIterator(event, TimeZone.getTimeZone("UTC")));
		} finally {
			Locale.setDefault(Locale.Category.FORMAT, original);
		}
	}

	@Test
	void convert_non_gregorian_default_calendar() {
		Locale original = Locale.getDefault(Locale.Category.FORMAT);
		try {
			Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag("th-TH-u-ca-buddhist"));

			TimeZone utc = TimeZone.getTimeZone("UTC");
			Date date = Date.from(Instant.parse("2016-03-25T14:00:00Z"));
			DateValue dateValue = new DateTimeValueImpl(2016, 3, 25, 14, 0, 0);

			assertEquals(dateValue, Google2445Utils.convert(new ICalDate(date), utc));
			assertEquals(date, Google2445Utils.convert(dateValue, utc));
		} finally {
			Locale.setDefault(Locale.Category.FORMAT, original);
		}
	}

	private static <T> void assertIteratorEquals(List<T> expectedList, Iterator<T> actualIt) {
		Iterator<T> expectedIt = expectedList.iterator();
		while (expectedIt.hasNext()) {
			T actual = actualIt.next();
			T expected = expectedIt.next();
			assertEquals(expected, actual);
		}
		assertFalse(actualIt.hasNext());
	}
}
