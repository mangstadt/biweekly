package biweekly.util;

import static biweekly.util.TestUtils.assertIterator;
import static biweekly.util.TestUtils.date;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import org.junit.jupiter.api.Test;

import com.github.mangstadt.vinnie.LaciToken;

import biweekly.util.com.google.ical.compat.javautil.DateIterator;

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
class RecurrenceTest {
	@Test
	void getDateIterator() {
		Recurrence recur = new Recurrence.Builder(Frequency.DAILY).count(5).build();
		Date start = date(2014, 11, 22, 10, 0, 0);

		//@formatter:off
		List<Date> expected = Arrays.asList(
			date(2014, 11, 22, 10, 0, 0),
			date(2014, 11, 23, 10, 0, 0),
			date(2014, 11, 24, 10, 0, 0),
			date(2014, 11, 25, 10, 0, 0),
			date(2014, 11, 26, 10, 0, 0)
		);
		//@formatter:on

		DateIterator it = recur.getDateIterator(start, TimeZone.getDefault());
		assertIterator(expected, it);
	}

	@Test
	void getDateIterator_gap_hour() {
		TimeZone pacificTimeZone = TimeZone.getTimeZone("America/Los_Angeles");
		Recurrence recur = new Recurrence.Builder(Frequency.WEEKLY).interval(1).count(3).build();
		Date start = date(2016, 3, 6, 2, 30, 0, pacificTimeZone);

		//@formatter:off
		List<Date> expected = Arrays.asList(
			date(2016, 3, 6, 2, 30, 0, pacificTimeZone),
			date(2016, 3, 13, 3, 30, 0, pacificTimeZone),
			date(2016, 3, 20, 2, 30, 0, pacificTimeZone)
		);
		//@formatter:on

		DateIterator it = recur.getDateIterator(start, pacificTimeZone);
		assertIterator(expected, it);
	}

	@Test
	void getDateIterator_overlap_hour() {
		TimeZone pacificTimeZone = TimeZone.getTimeZone("America/Los_Angeles");
		Recurrence recur = new Recurrence.Builder(Frequency.WEEKLY).interval(1).count(3).build();
		Date start = date(2016, 10, 30, 1, 30, 0, pacificTimeZone);

		//@formatter:off
		//first date will be in PDT while the second and third are PST
		List<Date> expected = Arrays.asList(
			date(2016, 10, 30, 1, 30, 0, pacificTimeZone),
			date(2016, 11, 6, 1, 30, 0, pacificTimeZone),
			date(2016, 11, 13, 1, 30, 0, pacificTimeZone)
		);
		//@formatter:on

		DateIterator it = recur.getDateIterator(start, pacificTimeZone);
		assertIterator(expected, it);
	}

	@Test
	void advanceDateIterator() {
		Date start = date(2014, 11, 22, 10, 0, 0);
		Date advanceTo = date(2014, 11, 24, 10, 0, 0);

		Recurrence recur = new Recurrence.Builder(Frequency.DAILY).count(5).build();
		DateIterator it = recur.getDateIterator(start, TimeZone.getDefault());
		it.advanceTo(advanceTo);

		//@formatter:off
		List<Date> expected = Arrays.asList(
			date(2014, 11, 24, 10, 0, 0),
			date(2014, 11, 25, 10, 0, 0),
			date(2014, 11, 26, 10, 0, 0)
		);
		//@formatter:on

		assertIterator(expected, it);
	}

	@Test
	void advanceDateIterator_negativeTimeZoneOffset() {
		TimeZone pacificTimeZone = TimeZone.getTimeZone("America/Los_Angeles");
		Date start = date(2016, 7, 1, 0, 1, 0, pacificTimeZone);
		Date advanceTo = date(2016, 7, 1, 6, 59, 0, pacificTimeZone); //advance iterator to time 1-minute less than the time zone offset

		//Note: date-time used for advancement must first be converted to UTC
		Recurrence recur = new Recurrence.Builder(Frequency.DAILY).count(4).build();
		DateIterator it = recur.getDateIterator(start, pacificTimeZone);
		it.advanceTo(advanceTo);

		//@formatter:off
		//first occurrence is skipped; the last three should be returned
		List<Date> expected = Arrays.asList(
			date(2016, 7, 2, 0, 1, 0, pacificTimeZone),
			date(2016, 7, 3, 0, 1, 0, pacificTimeZone),
			date(2016, 7, 4, 0, 1, 0, pacificTimeZone)
		);
		//@formatter:on

		assertIterator(expected, it);
	}

	@Test
	void advanceDateIterator_positiveTimeZoneOffset() {
		TimeZone singapore = TimeZone.getTimeZone("Asia/Singapore");
		Date start = date(2016, 7, 1, 0, 1, 0, singapore);
		Date advanceTo = date(2016, 7, 1, 0, 5, 0, singapore); //advance iterator 5-minutes from start time

		//Note: date-time used for advancement must first be converted to UTC
		Recurrence recur = new Recurrence.Builder(Frequency.DAILY).count(4).build();
		DateIterator it = recur.getDateIterator(start, singapore);
		it.advanceTo(advanceTo);

		//@formatter:off
		//first occurrence is skipped; the last three should be returned
		List<Date> expected = Arrays.asList(
			date(2016, 7, 2, 0, 1, 0, singapore),
			date(2016, 7, 3, 0, 1, 0, singapore),
			date(2016, 7, 4, 0, 1, 0, singapore)
		);
		//@formatter:on

		assertIterator(expected, it);
	}

	@Test
	void copy_xrule_is_mutable() {
		Recurrence recur = new Recurrence.Builder(Frequency.WEEKLY).build();
		new Recurrence.Builder(recur).xrule("NAME", "value").build();
	}

	@Test
	void builder_reuse() {
		Recurrence.Builder builder = new Recurrence.Builder(Frequency.HOURLY);
		Recurrence recur1 = builder.bySecond(1).byMinute(1).byHour(1).byMonthDay(1).byYearDay(1).byWeekNo(1).byMonth(1).bySetPos(1).byDay(DayOfWeek.MONDAY).xrule("x-one", "1").build();
		Recurrence recur2 = builder.bySecond(2).byMinute(2).byHour(2).byMonthDay(2).byYearDay(2).byWeekNo(2).byMonth(2).bySetPos(2).byDay(DayOfWeek.TUESDAY).xrule("x-two", "2").build();

		assertEquals(Arrays.asList(1), recur1.getBySecond());
		assertEquals(Arrays.asList(1, 2), recur2.getBySecond());

		assertEquals(Arrays.asList(1), recur1.getByMinute());
		assertEquals(Arrays.asList(1, 2), recur2.getByMinute());

		assertEquals(Arrays.asList(1), recur1.getByHour());
		assertEquals(Arrays.asList(1, 2), recur2.getByHour());

		assertEquals(Arrays.asList(1), recur1.getByMonthDay());
		assertEquals(Arrays.asList(1, 2), recur2.getByMonthDay());

		assertEquals(Arrays.asList(1), recur1.getByYearDay());
		assertEquals(Arrays.asList(1, 2), recur2.getByYearDay());

		assertEquals(Arrays.asList(1), recur1.getByWeekNo());
		assertEquals(Arrays.asList(1, 2), recur2.getByWeekNo());

		assertEquals(Arrays.asList(1), recur1.getByMonth());
		assertEquals(Arrays.asList(1, 2), recur2.getByMonth());

		assertEquals(Arrays.asList(1), recur1.getBySetPos());
		assertEquals(Arrays.asList(1, 2), recur2.getBySetPos());

		assertEquals(Arrays.asList(new ByDay(DayOfWeek.MONDAY)), recur1.getByDay());
		assertEquals(Arrays.asList(new ByDay(DayOfWeek.MONDAY), new ByDay(DayOfWeek.TUESDAY)), recur2.getByDay());

		Map<LaciToken, List<String>> expected = new HashMap<>();
		expected.put(new LaciToken("x-one"), Arrays.asList("1"));
		assertEquals(expected, recur1.getXRules());
		expected.put(new LaciToken("x-two"), Arrays.asList("2"));
		assertEquals(expected, recur2.getXRules());
	}
}
