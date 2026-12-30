package biweekly.util;

import java.util.Objects;

import biweekly.Messages;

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
 * Represents a "mailto" URI.
 * @author Michael Angstadt
 */
public class MailtoUri {
	private static final String SCHEME = "mailto:";
	private final String content;

	/**
	 * Creates a new mailto URI.
	 * @param content the part after the colon (e.g. the email address)
	 */
	public MailtoUri(String content) {
		this.content = content;
	}

	/**
	 * Attempts to parse the given string as a mailto URI.
	 * @param s the string
	 * @return the parsed URI
	 * @throws IllegalArgumentException if the string cannot be parsed as a
	 * mailto URI
	 */
	public static MailtoUri parse(String s) {
		String content = StringUtils.afterPrefixIgnoreCase(s, SCHEME);
		if (content == null) {
			throw Messages.INSTANCE.getIllegalArgumentException(27);
		}

		return new MailtoUri(content);
	}

	public String getContent() {
		return content;
	}

	@Override
	public String toString() {
		return SCHEME + content;
	}

	@Override
	public int hashCode() {
		return Objects.hash(content);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (obj == null) return false;
		if (getClass() != obj.getClass()) return false;
		MailtoUri other = (MailtoUri) obj;
		return Objects.equals(content, other.content);
	}
}
