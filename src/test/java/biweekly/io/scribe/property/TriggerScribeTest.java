package biweekly.io.scribe.property;

import static biweekly.util.TestUtils.date;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Date;

import org.junit.jupiter.api.Test;

import biweekly.ICalDataType;
import biweekly.io.scribe.property.Sensei.Check;
import biweekly.parameter.Related;
import biweekly.property.Trigger;
import java.time.Duration;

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
class TriggerScribeTest extends ScribeTest<Trigger> {
	private final Date datetime = date(2013, 6, 11, 13, 43, 2);
	private final String datetimeStr = "20130611T124302Z";
	private final String datetimeStrExt = "2013-06-11T12:43:02Z";

	private final Duration duration = Duration.ofHours(2);
	private final String durationStr = "PT2H";

	private final Trigger withDateTime = new Trigger(datetime);
	private final Trigger withDuration = new Trigger(duration, Related.START);
	private final Trigger withNegativeDuration = new Trigger(Duration.ofMinutes(-90), Related.START);
	private final Trigger empty = new Trigger((Date) null);

	public TriggerScribeTest() {
		super(new TriggerScribe());
	}

	@Test
	void dataType() {
		sensei.assertDataType(withDateTime).run(ICalDataType.DATE_TIME);
		sensei.assertDataType(withDuration).run(ICalDataType.DURATION);
		sensei.assertDataType(empty).run(ICalDataType.DURATION);
	}

	@Test
	void writeText() {
		sensei.assertWriteText(withDateTime).run(datetimeStr);
		sensei.assertWriteText(withDuration).run(durationStr);
		sensei.assertWriteText(withNegativeDuration).run("-PT1H30M");
		sensei.assertWriteText(empty).run("");
	}

	@Test
	void parseText() {
		sensei.assertParseText(datetimeStr).run(is(withDateTime));
		sensei.assertParseText(durationStr).run(is(withDuration));
		sensei.assertParseText("invalid").cannotParse(25);
		sensei.assertParseText("").cannotParse(25);
	}

	@Test
	void writeXml_date() {
		sensei.assertWriteXml(withDateTime).run("<date-time>" + datetimeStrExt + "</date-time>");
		sensei.assertWriteXml(withDuration).run("<duration>" + durationStr + "</duration>");
		sensei.assertWriteXml(withNegativeDuration).run("<duration>-PT1H30M</duration>");
		sensei.assertWriteXml(empty).run("<duration/>");
	}

	@Test
	void parseXml_date() {
		sensei.assertParseXml("<date-time>" + datetimeStrExt + "</date-time>").run(is(withDateTime));
		sensei.assertParseXml("<duration>" + durationStr + "</duration>").run(is(withDuration));

		//prefers <duration> element if both elements exist
		sensei.assertParseXml("<duration>" + durationStr + "</duration><date-time>" + datetimeStrExt + "</date-time>").run(is(withDuration));

		sensei.assertParseXml("<date-time>invalid</date-time>").cannotParse(27);
		sensei.assertParseXml("<duration>invalid</duration>").cannotParse(26);
		sensei.assertParseXml("").cannotParse(23);
	}

	@Test
	void writeJson_date() {
		sensei.assertWriteJson(withDateTime).run(datetimeStrExt);
		sensei.assertWriteJson(withDuration).run(durationStr);
		sensei.assertWriteJson(withNegativeDuration).run("-PT1H30M");
		sensei.assertWriteJson(empty).run("");
	}

	@Test
	void parseJson_date() {
		sensei.assertParseJson(datetimeStrExt).run(is(withDateTime));
		sensei.assertParseJson(durationStr).run(is(withDuration));
		sensei.assertParseJson("invalid").cannotParse(25);
		sensei.assertParseJson("").cannotParse(25);
	}

	private Check<Trigger> is(Trigger expected) {
		return (actual, context) -> {
			assertEquals(expected.getDate(), actual.getDate());
			assertEquals(expected.getDuration(), actual.getDuration());
		};
	}
}
