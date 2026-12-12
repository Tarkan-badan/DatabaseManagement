package org.texttechnologylab.ppr.badan.data.impl;

import org.bson.Document;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;
import org.texttechnologylab.data.ParliamentObject;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.text.ParseException;
import java.util.Date;

/**
 * Implements a speech, created from a MongoDB document
 * The speaker is referenced by its ID and can be attached afterwards
 */
public class Speech_Impl implements Speech {
    public static final String KEY_ID = "_id";
    public static final String KEY_SPEAKER_ID = "speaker";
    public static final String KEY_TEXT = "content";
    public static final String KEY_DATE = "datum";
    public static final String KEY_AGENDA_ITEM = "top";
    public static final String KEY_WP = "wp";
    public static final String KEY_PROTOCOL_ID = "protocolid";

    private final String id;
    private final String speakerID;
    private final String text;
    private final Date date;
    private final String agendaItem;
    private final int wp;
    private Speaker speaker;
    private final int protocolID;

    /**
     * Creates a speech
     * @param document database document of the speech
     */

    public Speech_Impl(Document document) {
        this.id = asString(document.get(KEY_ID));
        this.speakerID = asString(document.get(KEY_SPEAKER_ID));
        this.text = document.getString(KEY_TEXT);
        this.date = document.getDate(KEY_DATE);
        this.agendaItem = document.getString(KEY_AGENDA_ITEM);
        this.wp = readInt(document.get(KEY_WP));
        this.protocolID = readInt(document.get(KEY_PROTOCOL_ID));
    }

    /**
     * Attaches the speaker to the apropriate speech.
     * @param speaker the speaker (What a suprise)
     */
    public void setSpeaker(Speaker speaker) {
        this.speaker = speaker;
    }

    /**
     * Returns the speakers ID
     * @return ID of the speaker, or null if no is stored
     */
    public String getSpeakerID(){
        return speakerID;
    }


    /**
     * Returns the agenda item the speech belongs to.
     *
     * @return the agenda item, or null
     */
    public String getAgendaItem() {
        return agendaItem;
    }

    /**
     *
     * @return content of the speech
     */
    @Override
    public String getText() {
        return text;
    }

    /**
     *
     * @return speaker of the speech
     */
    @Override
    public Speaker getSpeaker() {
        return speaker;
    }

    /**
     *
     * @return wahl periode for the speech
     */
    @Override
    public int getWP() {
        return wp;
    }

    /**
     *
     * @return date of the speech
     * @throws ParseException
     */
    @Override
    public Date getDate() throws ParseException {
        return date;
    }

    /**
     *
     * @return protocolID from the protocol the speech is in
     */
    @Override
    public int getProtocolID() {
        return protocolID;
    }

    /**
     *
     * @return id of the Speech
     */
    @Override
    public String getID() {
        return id;
    }

    /**
     * Function to make sure we do not double entries
     * @param other the object to be compared.
     * @return id thats required
     */
    @Override
    public int compareTo(@NotNull ParliamentObject other) {
        if (other instanceof Speech speech) {
            Date otherDate = null;
            try {
                otherDate = speech.getDate();
            } catch (ParseException e) {
            }
            if (date != null && otherDate != null) {
                int byDate = date.compareTo(otherDate);
                if (byDate != 0) {
                    return byDate;
                }
            }
        }
        return Speaker_Impl.compareNullable(id, other.getID());
    }

    /**
     * Creates a JSON object from the given data of this object
     * @return JSONObject of a speaker
     */
    @Override
    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        json.put("id", Speaker_Impl.nullSafe(id));
        json.put("date", Speaker_Impl.nullSafe(Speaker_Impl.formatDate(date)));
        json.put("wp", wp);
        json.put("agendaItem", Speaker_Impl.nullSafe(agendaItem));
        json.put("protocolID", protocolID);

        JSONObject speakerJson = new JSONObject();
        speakerJson.put("id", Speaker_Impl.nullSafe(speakerID));
        if (speaker != null) {
            speakerJson.put("firstName", Speaker_Impl.nullSafe(speaker.getFirstName()));
            speakerJson.put("name", Speaker_Impl.nullSafe(speaker.getName()));
            speakerJson.put("party", Speaker_Impl.nullSafe(speaker.getParty()));
        }
        json.put("speaker", speakerJson);

        json.put("text", Speaker_Impl.nullSafe(text));
        return json;
    }

    /**
     * Returns a short readble representation from the data
     *
     * @return readable representation
     */
    @Override
    public String toString() {
        String person;
        if (speaker != null){
            person = speaker.toString();
        } else {
            person = "speaker " + speakerID;
        }
        return "Speech " + id + " by " + person + " on  " + Speaker_Impl.formatDate(date);
    }

    /**
     * Turns any value to a text
     * @param raw raw value from the document
     * @return the value as String or null if it is missing
     */
    private static String asString(Object raw) {
        if (raw == null) {
            return null;
        }
        return raw.toString();
    }

    /**
     * Reads a number and turns it to its respective int, long or double
     * @param raw data not clear data type
     * @return int from the raw data
     */

    private static int readInt(Object raw) {
        if (raw instanceof Number number) {
            return number.intValue();
        }
        return 0;
    }
}
