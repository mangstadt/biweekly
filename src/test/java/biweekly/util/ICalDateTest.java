package biweekly.util;

import static biweekly.util.TestUtils.date;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Date;

import org.junit.jupiter.api.Test;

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
class ICalDateTest {
	@Test
	void equals_() {
		ICalDate date1 = new ICalDate(date(2014, 10, 1, 12, 0, 0), true);
		ICalDate date2 = new ICalDate(date(2014, 10, 1, 12, 0, 0), true);
		assertEquals(date1, date2);

		date1 = new ICalDate(date(2014, 10, 1, 12, 0, 0), false);
		date2 = new ICalDate(date(2014, 10, 1, 12, 0, 0), false);
		assertEquals(date1, date2);
	}

	@Test
	void equals_hasTime() {
		ICalDate date1 = new ICalDate(date(2014, 10, 1, 12, 0, 0), true);
		ICalDate date2 = new ICalDate(date(2014, 10, 1, 12, 0, 0), false);
		assertNotEquals(date1, date2);
	}

	@Test
	void equals_ignore_components() {
		ICalDate date1 = new ICalDate(date(2014, 10, 1, 12, 0, 0), new DateTimeComponents(2014, 10, 1, 12, 0, 0, false), true);
		ICalDate date2 = new ICalDate(date(2014, 10, 1, 12, 0, 0), new DateTimeComponents(1990, 10, 1, 12, 0, 0, false), true);
		assertEquals(date1, date2);
	}

	@Test
	void equals_java_date() {
		ICalDate date1 = new ICalDate(date(2014, 10, 1, 12, 0, 0), true);
		Date date2 = date(2014, 10, 1, 12, 0, 0);
		assertEquals(date1, date2);
		assertEquals(date2, date1);

		date1 = new ICalDate(date(2014, 10, 1, 12, 0, 0), false);
		date2 = date(2014, 10, 1, 0, 0, 0);
		assertEquals(date1, date2);
		assertEquals(date2, date1);
	}

	@Test
	void equals_other_object() {
		ICalDate date1 = new ICalDate(date(2014, 10, 1, 12, 0, 0), true);
		String date2 = "string";
		assertNotEquals(date1, date2);
	}

	@Test
	void truncate_time_for_dates() {
		ICalDate date = new ICalDate(date(2014, 10, 1, 12, 0, 0), false);
		assertEquals(date(2014, 10, 1, 0, 0, 0), date);
	}

	@Test
	void createOrNull() {
		ICalDate date = ICalDate.createOrNull(null);
		assertNull(date);

		date = ICalDate.createOrNull(date(2014, 10, 1, 12, 0, 0));
		assertEquals(new ICalDate(date(2014, 10, 1, 12, 0, 0)), date);
		
		date = ICalDate.createOrNull(new ICalDate(date(2014, 10, 1, 12, 0, 0)));
		assertEquals(new ICalDate(date(2014, 10, 1, 12, 0, 0)), date);
	}
}
