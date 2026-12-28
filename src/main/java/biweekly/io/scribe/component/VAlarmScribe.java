package biweekly.io.scribe.component;

import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import biweekly.ICalVersion;
import biweekly.component.ICalComponent;
import biweekly.component.VAlarm;
import biweekly.io.DataModelConversionException;
import biweekly.parameter.Related;
import biweekly.property.Action;
import biweekly.property.Attachment;
import biweekly.property.Attendee;
import biweekly.property.AudioAlarm;
import biweekly.property.DateDue;
import biweekly.property.DateEnd;
import biweekly.property.DateStart;
import biweekly.property.Description;
import biweekly.property.DisplayAlarm;
import biweekly.property.DurationProperty;
import biweekly.property.EmailAlarm;
import biweekly.property.ProcedureAlarm;
import biweekly.property.Repeat;
import biweekly.property.Trigger;
import biweekly.property.VCalAlarmProperty;
import biweekly.property.ValuedProperty;
import biweekly.util.ContentId;
import biweekly.util.ICalDuration;
import biweekly.util.StringUtils;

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
public class VAlarmScribe extends ICalComponentScribe<VAlarm> {
	public VAlarmScribe() {
		super(VAlarm.class, "VALARM");
	}

	@Override
	protected VAlarm _newInstance() {
		return new VAlarm(null, null);
	}

	@Override
	public void checkForDataModelConversions(VAlarm component, ICalComponent parent, ICalVersion version) {
		if (version != ICalVersion.V1_0) {
			return;
		}

		VCalAlarmProperty vcalAlarm = convert(component, parent);
		if (vcalAlarm == null) {
			return;
		}

		DataModelConversionException e = new DataModelConversionException(null);
		e.getProperties().add(vcalAlarm);
		throw e;
	}

	@Override
	public Set<ICalVersion> getSupportedVersions() {
		return EnumSet.of(ICalVersion.V2_0_DEPRECATED, ICalVersion.V2_0);
	}

	/**
	 * Converts a {@link VAlarm} component to a vCal alarm property.
	 * @param valarm the component
	 * @param parent the component's parent
	 * @return the vCal alarm property or null if it cannot be converted
	 */
	private static VCalAlarmProperty convert(VAlarm valarm, ICalComponent parent) {
		VCalAlarmProperty property = create(valarm);
		if (property == null) {
			return null;
		}

		property.setStart(determineStartDate(valarm, parent));

		DurationProperty duration = valarm.getDuration();
		if (duration != null) {
			property.setSnooze(duration.getValue());
		}

		Repeat repeat = valarm.getRepeat();
		if (repeat != null) {
			property.setRepeat(repeat.getValue());
		}

		return property;
	}

	/**
	 * Creates a new {@link VCalAlarmProperty} based on the given {@link VAlarm}
	 * component, setting fields that are common to all
	 * {@link VCalAlarmProperty} classes.
	 * @param valarm the source component
	 * @return the property or null if it cannot be created
	 */
	private static VCalAlarmProperty create(VAlarm valarm) {
		Action action = valarm.getAction();
		if (action == null) {
			return null;
		}

		if (action.isAudio()) {
			return createAudioAlarm(valarm);
		}

		if (action.isDisplay()) {
			return createDisplayAlarm(valarm);
		}

		if (action.isEmail()) {
			return createEmailAlarm(valarm);
		}

		if (action.isProcedure()) {
			return createProcedureAlarm(valarm);
		}

		return null;
	}

	private static AudioAlarm createAudioAlarm(VAlarm valarm) {
		AudioAlarm aalarm = new AudioAlarm();

		List<Attachment> attachments = valarm.getAttachments();
		if (!attachments.isEmpty()) {
			Attachment firstAttachment = attachments.get(0);

			String formatType = firstAttachment.getFormatType();
			if (formatType != null) {
				String type = removeAudioIfPresent(formatType);
				aalarm.setParameter("TYPE", type);
			}

			byte[] data = firstAttachment.getData();
			if (data != null) {
				aalarm.setData(data);
			}

			String uri = firstAttachment.getUri();
			if (uri != null) {
				String contentId = ContentId.parseUri(uri);
				if (contentId == null) {
					aalarm.setUri(uri);
				} else {
					aalarm.setContentId(contentId);
				}
			}
		}

		return aalarm;
	}

	private static String removeAudioIfPresent(String formatType) {
		String subType = StringUtils.afterPrefixIgnoreCase(formatType, "audio/");
		return (subType == null) ? formatType : subType;
	}

	private static DisplayAlarm createDisplayAlarm(VAlarm valarm) {
		Description description = valarm.getDescription();
		String text = ValuedProperty.valueOf(description);
		return new DisplayAlarm(text);
	}

	private static EmailAlarm createEmailAlarm(VAlarm valarm) {
		List<Attendee> attendees = valarm.getAttendees();
		String email = attendees.isEmpty() ? null : attendees.get(0).getEmail();
		EmailAlarm malarm = new EmailAlarm(email);

		Description description = valarm.getDescription();
		String note = ValuedProperty.valueOf(description);
		malarm.setNote(note);

		return malarm;
	}

	private static ProcedureAlarm createProcedureAlarm(VAlarm valarm) {
		Description description = valarm.getDescription();
		String path = ValuedProperty.valueOf(description);
		return new ProcedureAlarm(path);
	}

	/**
	 * Determines what the alarm property's start date should be.
	 * @param valarm the component that is being converted to a vCal alarm
	 * property
	 * @param parent the component's parent
	 * @return the start date or null if it cannot be determined
	 */
	private static Date determineStartDate(VAlarm valarm, ICalComponent parent) {
		Trigger trigger = valarm.getTrigger();
		if (trigger == null) {
			return null;
		}

		Date triggerStart = trigger.getDate();
		if (triggerStart != null) {
			return triggerStart;
		}

		ICalDuration triggerDuration = trigger.getDuration();
		if (triggerDuration == null) {
			return null;
		}

		if (parent == null) {
			return null;
		}

		Related related = trigger.getRelated();
		if (related == null) {
			//RFC 5545, section 3.2.14: START is the default
			related = Related.START;
		}

		Date date = null;
		if (related == Related.START) {
			date = ValuedProperty.valueOf(parent.getProperty(DateStart.class));
		} else if (related == Related.END) {
			date = ValuedProperty.valueOf(parent.getProperty(DateEnd.class));
			if (date == null) {
				//to-dos use DUE instead of DTEND
				date = ValuedProperty.valueOf(parent.getProperty(DateDue.class));
			}
			if (date == null) {
				Date dateStart = ValuedProperty.valueOf(parent.getProperty(DateStart.class));
				ICalDuration duration = ValuedProperty.valueOf(parent.getProperty(DurationProperty.class));
				if (duration != null && dateStart != null) {
					date = duration.add(dateStart);
				}
			}
		}

		return (date == null) ? null : triggerDuration.add(date);
	}
}
