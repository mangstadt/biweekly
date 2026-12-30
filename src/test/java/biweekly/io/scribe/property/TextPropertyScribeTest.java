package biweekly.io.scribe.property;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import biweekly.ICalDataType;
import biweekly.ICalVersion;
import biweekly.io.scribe.property.Sensei.Check;
import biweekly.io.scribe.property.TextPropertyScribeTest.TextPropertyImpl;
import biweekly.property.Source;
import biweekly.property.TextProperty;
import biweekly.property.TimezoneUrl;
import biweekly.property.Url;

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
class TextPropertyScribeTest extends ScribeTest<TextPropertyImpl> {
	private final String value = "the;text";
	private final TextPropertyImpl withValue = new TextPropertyImpl(value);
	private final TextPropertyImpl empty = new TextPropertyImpl(null);

	public TextPropertyScribeTest() {
		super(new TextPropertyMarshallerImpl());
	}

	@Test
	void writeText() {
		sensei.assertWriteText(withValue).run("the\\;text");
		sensei.assertWriteText(empty).run("");
	}

	@Test
	void writeText_uri() {
		String uri = "https://example.com/maps/@47.6,-122.3,15z;a=1";

		new Sensei<>(new UrlScribe()).assertWriteText(new Url(uri)).run(uri);
		new Sensei<>(new TimezoneUrlScribe()).assertWriteText(new TimezoneUrl(uri)).run(uri);
		new Sensei<>(new SourceScribe()).assertWriteText(new Source(uri)).run(uri);

		TextPropertyMarshallerImpl marshaller = new TextPropertyMarshallerImpl(ICalDataType.URI);
		Sensei<TextPropertyImpl> sensei = new Sensei<>(marshaller);
		sensei.assertWriteText(withValue).run(value);
		sensei.assertWriteText(empty).run("");
	}

	/**
	 * Files that contain escaped URIs, such as those made by earlier versions
	 * of this library, are still read correctly.
	 */
	@Test
	void parseText_uri() {
		TextPropertyMarshallerImpl marshaller = new TextPropertyMarshallerImpl(ICalDataType.URI);
		Sensei<TextPropertyImpl> sensei = new Sensei<>(marshaller);

		sensei.assertParseText("the\\;text").run(has(value));
		sensei.assertParseText(value).run(has(value));
	}

	@Test
	void parseText() {
		sensei.assertParseText("the\\;text").run(has(value));
		sensei.assertParseText(value).run(has(value));
		sensei.assertParseText("").run(has(""));
	}

	@Test
	void writeXml() {
		sensei.assertWriteXml(withValue).run("<text>" + value + "</text>");
		sensei.assertWriteXml(empty).run("<text/>");
	}

	@Test
	void writeXml_data_type() {
		TextPropertyMarshallerImpl marshaller = new TextPropertyMarshallerImpl(ICalDataType.CAL_ADDRESS);
		Sensei<TextPropertyImpl> sensei = new Sensei<>(marshaller);

		sensei.assertWriteXml(withValue).run("<cal-address>" + value + "</cal-address>");
		sensei.assertWriteXml(empty).run("<cal-address/>");
	}

	@Test
	void parseXml() {
		sensei.assertParseXml("<text>" + value + "</text>").run(has(value));
		sensei.assertParseXml("").cannotParse(23);
	}

	@Test
	void parseXml_data_type() {
		TextPropertyMarshallerImpl marshaller = new TextPropertyMarshallerImpl(ICalDataType.CAL_ADDRESS);
		Sensei<TextPropertyImpl> sensei = new Sensei<>(marshaller);

		sensei.assertParseXml("<cal-address>" + value + "</cal-address>").run(has(value));
	}

	@Test
	void writeJson() {
		sensei.assertWriteJson(withValue).run(value);
		sensei.assertWriteJson(empty).run((String) null);
	}

	@Test
	void parseJson() {
		sensei.assertParseJson(value).run(has(value));
		sensei.assertParseJson("").run(has(""));
	}

	public static class TextPropertyMarshallerImpl extends TextPropertyScribe<TextPropertyImpl> {
		public TextPropertyMarshallerImpl() {
			super(TextPropertyImpl.class, "TEXT");
		}

		public TextPropertyMarshallerImpl(ICalDataType dataType) {
			super(TextPropertyImpl.class, "TEXT", dataType);
		}

		@Override
		protected TextPropertyImpl newInstance(String value, ICalVersion version) {
			return new TextPropertyImpl(value);
		}
	}

	public static class TextPropertyImpl extends TextProperty {
		public TextPropertyImpl(String value) {
			super(value);
		}
	}

	private Check<TextPropertyImpl> has(String expected) {
		return (actual, context) -> {
			assertEquals(expected, actual.getValue());
		};
	}
}
