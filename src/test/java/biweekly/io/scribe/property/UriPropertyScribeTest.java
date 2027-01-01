package biweekly.io.scribe.property;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import biweekly.ICalVersion;
import biweekly.io.scribe.property.Sensei.Check;
import biweekly.io.scribe.property.UriPropertyScribeTest.UriPropertyImpl;
import biweekly.property.UriProperty;

/*
 Copyright (c) 2013-2027, Michael Angstadt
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
class UriPropertyScribeTest extends ScribeTest<UriPropertyImpl> {
	/*
	 * Special chars should not be escaped.
	 */
	private final String value = "https://www.google.com/maps/@47.6,-122.3,15z;\\";
	private final UriPropertyImpl withValue = new UriPropertyImpl(value);

	/*
	 * Values should not be unescaped.
	 */
	private final String valueBackslash = "https://www.google.com/maps/@47.6\\,-122.3,15z";
	private final UriPropertyImpl withValueBackslash = new UriPropertyImpl(valueBackslash);

	private final UriPropertyImpl empty = new UriPropertyImpl(null);

	public UriPropertyScribeTest() {
		super(new UriPropertyScribeImpl());
	}

	@Test
	void writeText() {
		sensei.assertWriteText(withValue).run(value);
		sensei.assertWriteText(withValueBackslash).run(valueBackslash);
		sensei.assertWriteText(empty).run("");
	}

	@Test
	void parseText() {
		sensei.assertParseText(value).run(has(value));
		sensei.assertParseText(valueBackslash).run(has(valueBackslash));
		sensei.assertParseText("").run(has(""));
	}

	public static class UriPropertyScribeImpl extends UriPropertyScribe<UriPropertyImpl> {
		public UriPropertyScribeImpl() {
			super(UriPropertyImpl.class, "URI");
		}

		@Override
		protected UriPropertyImpl newInstance(String value, ICalVersion version) {
			return new UriPropertyImpl(value);
		}
	}

	public static class UriPropertyImpl extends UriProperty {
		public UriPropertyImpl(String value) {
			super(value);
		}
	}

	private Check<UriPropertyImpl> has(String expected) {
		return (actual, context) -> {
			assertEquals(expected, actual.getValue());
		};
	}
}
