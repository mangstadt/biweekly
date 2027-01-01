package biweekly.property;

import java.util.List;

import biweekly.parameter.Feature;
import biweekly.util.DataUri;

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
 * <p>
 * Contains information used for accessing a conference system.
 * </p>
 * <p>
 * <b>Code sample:</b>
 * </p>
 * 
 * <pre class="brush:java">
 * VEvent event = new VEvent();
 * 
 * Conference conference = new Conference("tel:+1-412-555-0123,,,654321");
 * conference.setLabel("Audio conference, access code=77869");
 * conference.getFeatures().add(Feature.AUDIO);
 * conference.getFeatures().add(Feature.PHONE);
 * event.addConference(conference);
 * </pre>
 * @author Michael Angstadt
 * @see <a
 * href="http://tools.ietf.org/html/draft-ietf-calext-extensions-01#page-11">draft-ietf-calext-extensions-01
 * p.11</a>
 */
public class Conference extends UriProperty {
	/**
	 * Creates a conference property.
	 * @param uri the uri
	 */
	public Conference(String uri) {
		super(uri);
	}

	/**
	 * Copy constructor.
	 * @param original the property to make a copy of
	 */
	public Conference(Conference original) {
		super(original);
	}

	/**
	 * Creates a conference property with a plain-text value encoded as a data
	 * URI.
	 * @param value the value
	 * @return the conference property
	 */
	public static Conference plainText(String value) {
		return new Conference(new DataUri(value).toString());
	}

	/**
	 * Gets the list that holds the features that this conference supports (for
	 * example, audio and video).
	 * @return the features (this list is mutable)
	 */
	public List<Feature> getFeatures() {
		return parameters.getFeatures();
	}

	@Override
	public String getLabel() {
		return super.getLabel();
	}

	@Override
	public void setLabel(String label) {
		super.setLabel(label);
	}

	/**
	 * Attempts to parse this property's URI value as a plain-text data URI.
	 * @return the plain-text value or null if it can't be parsed in that way
	 */
	public String getValueAsPlainText() {
		if (value == null) {
			return null;
		}

		try {
			return DataUri.parse(value.toString()).getText();
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	/**
	 * Set's this property's URI value as a plain-text data URI.
	 * @param text the text
	 */
	public void setValueAsPlainText(String text) {
		setValue((text == null) ? null : new DataUri(text).toString());
	}

	@Override
	public Conference copy() {
		return new Conference(this);
	}
}
