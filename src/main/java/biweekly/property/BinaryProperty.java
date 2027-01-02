package biweekly.property;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import biweekly.ICalVersion;
import biweekly.ValidationWarning;
import biweekly.component.ICalComponent;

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
 * A property whose value is a binary resource (such as an image or document).
 * @author Michael Angstadt
 */
public class BinaryProperty extends ICalProperty {
	protected InputStreamSupplier dataSupplier;
	protected byte[] data;
	protected String uri;

	/**
	 * Creates a new binary property, setting its value to the contents of the
	 * given file. The file will not be read until the property is serialized.
	 * @param file a file containing the binary data
	 */
	public BinaryProperty(Path file) {
		this(() -> new BufferedInputStream(Files.newInputStream(file)));
	}

	/**
	 * Creates a new binary property, setting its value to the given data
	 * supplier. This allows the data to be streamed during serialization
	 * instead of stored in memory like {@link #BinaryProperty(byte[])}.
	 * @param dataSupplier the data supplier
	 */
	public BinaryProperty(InputStreamSupplier dataSupplier) {
		this.dataSupplier = dataSupplier;
	}

	/**
	 * Creates a new binary property, setting its value to the given byte array.
	 * @param data the binary data
	 */
	public BinaryProperty(byte[] data) {
		this.data = data;
	}

	/**
	 * Creates a new binary property, setting its value to a URI.
	 * @param uri a URL pointing to the resource (e.g.
	 * "https://example.com/image.png")
	 */
	public BinaryProperty(String uri) {
		this.uri = uri;
	}

	/**
	 * Copy constructor.
	 * @param original the property to make a copy of
	 */
	public BinaryProperty(BinaryProperty original) {
		super(original);
		dataSupplier = original.dataSupplier;
		data = (original.data == null) ? null : original.data.clone();
		uri = original.uri;
	}

	/**
	 * Gets the property's binary data.
	 * @return the data supplier
	 */
	public InputStreamSupplier getDataSupplier() {
		return dataSupplier;
	}

	/**
	 * Sets the property's value to a data supplier.
	 * @param dataSupplier the data supplier
	 */
	public void setDataSupplier(InputStreamSupplier dataSupplier) {
		this.dataSupplier = dataSupplier;
		data = null;
		uri = null;
	}

	/**
	 * Gets the property's binary data.
	 * @return the binary data or null if not set
	 */
	public byte[] getData() {
		return data;
	}

	/**
	 * Sets the property's value to a byte array.
	 * @param data the binary data
	 */
	public void setData(byte[] data) {
		dataSupplier = null;
		this.data = data;
		uri = null;
	}

	/**
	 * Gets the property's URI.
	 * @return the URI (e.g. "http://example.com/image.png") or null if not set
	 */
	public String getUri() {
		return uri;
	}

	/**
	 * Sets the property's value to a URI.
	 * @param uri the URI (e.g. "http://example.com/image.png")
	 */
	public void setUri(String uri) {
		dataSupplier = null;
		data = null;
		this.uri = uri;
	}

	@Override
	public String getFormatType() {
		return super.getFormatType();
	}

	@Override
	public void setFormatType(String formatType) {
		super.setFormatType(formatType);
	}

	@Override
	protected void validate(List<ICalComponent> components, ICalVersion version, List<ValidationWarning> warnings) {
		if (uri == null && data == null && dataSupplier == null) {
			warnings.add(new ValidationWarning(26));
		}
	}

	@Override
	protected Map<String, Object> toStringValues() {
		Map<String, Object> values = new LinkedHashMap<>();
		values.put("dataSupplier", (dataSupplier == null) ? "null" : "set");
		values.put("data", (data == null) ? "null" : "length: " + data.length);
		values.put("uri", uri);
		return values;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + Arrays.hashCode(data);
		result = prime * result + Objects.hash(dataSupplier, uri);
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (obj == null) return false;
		if (!super.equals(obj)) return false;
		if (getClass() != obj.getClass()) return false;
		BinaryProperty other = (BinaryProperty) obj;
		return Arrays.equals(data, other.data) && Objects.equals(dataSupplier, other.dataSupplier) && Objects.equals(uri, other.uri);
	}

	@FunctionalInterface
	public interface InputStreamSupplier {
		InputStream get() throws IOException;
	}
}
