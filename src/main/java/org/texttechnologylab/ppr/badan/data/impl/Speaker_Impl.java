package org.texttechnologylab.ppr.badan.data.impl;

import org.bson.Document;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;
import org.texttechnologylab.data.ParliamentObject;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Implementation of a member of parlament,  created from a document
 */

public class Speaker_Impl implements Speaker {
    public static final String KEY_ID = "_id";
    public static final String KEY_FIRST_NAME = "vorname";
    public static final String KEY_NAME = "name";
    public static final String KEY_ACADEMIC_TITLE = "akademischer_titel";
    public static final String KEY_PROFESSION = "beruf";
    public static final String KEY_PARTY = "partei";
    public static final String KEY_BIRTHDAY = "geburtstag";
    public static final String KEY_DATE_OF_DEATH = "sterbedatum";
    public static final String KEY_PERIODS = "perioden";

    private final String id;
    private final String firstName;
    private final String name;
    private final String academicTitle;
    private final String profession;
    private final String party;
    private final Date birthday;
    private final Date dateOfDeath;
    private final Set<Integer> periods;
    private List<Speech> speeches = new ArrayList<>();

    /**
     * Creates a member of the parliament.
     * @param document database document of the speaker
     */
    public Speaker_Impl(Document document) {
        Object rawId = document.get(KEY_ID);
        if (rawId == null) {
            this.id = null;
        } else {
            this.id = rawId.toString();
        }
        this.firstName = document.getString(KEY_FIRST_NAME);
        this.name = document.getString(KEY_NAME);
        this.academicTitle = document.getString(KEY_ACADEMIC_TITLE);
        this.profession = document.getString(KEY_PROFESSION);
        this.party = document.getString(KEY_PARTY);
        this.birthday = document.getDate(KEY_BIRTHDAY);
        this.dateOfDeath = document.getDate(KEY_DATE_OF_DEATH);
        this.periods = readPeriods(document.get(KEY_PERIODS));

    }

    /**
     * Converts the numbers to a list from the database into a sorted set of integers.
     *
     * @param raw value of the periods field
     * @return sorted set of periods, empty if none are stored
     */

    private static Set<Integer> readPeriods(Object raw) {
        Set<Integer> result = new TreeSet<>();
        if (raw instanceof List<?> list) {
            for (Object entry : list){
                if (entry instanceof Number number) {
                    result.add(number.intValue());
            }
        }
    }
    return result;
}

    /**
     *
     * @return ID of the speaker
     */
    @Override
    public String getID() {
        return id;
    }
    /**
     * @return Speakers family name
      */

    @Override
    public String getName() {
        return name;
    }

    /**
     *
     * @return Speakers first name
     */
    @Override
    public String getFirstName() {
        return firstName;
    }

    /**
     *
     * @return Speakers profession
     */
    @Override
    public String getProfession() {
        return profession;
    }

    /**
     *
     * @return Speakers birthday
     */
    @Override
    public Date getBirthday() {
        return birthday;
    }

    /**
     *
     * @return Speakers dateofdeath
     */
    @Override
    public Date getDateofDeath() {
        return dateOfDeath;
    }

    /**
     *
     * @return Speakers Academictitle
     */
    @Override
    public String getAcademicTitle() {
        return academicTitle;
    }

    /**
     *
     * @return Speakers Party
     */
    @Override
    public String getParty() {
        return party;
    }

    /**
     *
     * @return the periods are Speaker participated in
     */
    @Override
    public Set<Integer> getPeriods() {
        return periods;
    }

    /**
     *
     * @return the speeches a Speaker has done even if they are not a speaker
     */
    @Override
    public List<Speech> getSpeeches() {
        return speeches;
    }

    /**
     * Function to make sure we do not double entries
     * @param other the object to be compared.
     * @return id thats required
     */
    @Override
    public int compareTo(@NotNull ParliamentObject other) {
        if (other instanceof Speaker speaker) {
            int byName = compareNullable(name, speaker.getName());
            if (byName != 0) {
                return byName;
            }
            return compareNullable(firstName, speaker.getFirstName());
        }
        return compareNullable(id,other.getID());
    }

    /**
     * Creates a JSON object from the given data of this object
     * @return JSONObject of a speaker
     */
    @Override
    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        json.put("id", nullSafe(id));
        json.put("firstName", nullSafe(firstName));
        json.put("name", nullSafe(name));
        json.put("academicTitle", nullSafe(academicTitle));
        json.put("profession", nullSafe(profession));
        json.put("party", nullSafe(party));
        json.put("dateOfDeath", nullSafe(formatDate(dateOfDeath)));
        json.put("birthday", nullSafe(formatDate(birthday)));
        json.put("periods", new JSONArray(periods));
        return json;
    }

    /**
     *
     * @return a formatted String
     */
    @Override
    public String toString() {
        String title = "";
        if (academicTitle != null && !academicTitle.isBlank()){
            title = academicTitle + " ";
        }
        return title + firstName + " " + name + " ( " + party + " ) ";
    }

    /**
     * Formats a date as yyyy-MM-dd.
     * @param date the date, may be null
     * @return formatted date or null
     */

    static String formatDate(Date date){
        if ( date  ==  null) {
            return null;
        }
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        format.setTimeZone(TimeZone.getTimeZone("Europe/Berlin"));
        return format.format(date);
    }

    /**
     *  Replaces null with JSONObject.NULL so the key still appears in the JSON output
     * @param value
     * @return the value or JSONObject.NULL
     */
    static Object nullSafe(Object value) {
        if (value == null){
            return JSONObject.NULL;
        }
        return value;
    }

    /**
     * Comares two strings
     *
     * @param a first string
     * @param b second string
     * @return comparison result
     */

    static int compareNullable(String a, String b){
        if( a == null) {
            if (b == null) {
                return 0;
            } else {
                return -1;
            }
        }
            if (b == null) {
                return 1;
            }
            return a.compareToIgnoreCase(b);
        }

    }
