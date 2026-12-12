package org.texttechnologylab.ppr.badan.data.impl;

import org.bson.Document;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;
import org.texttechnologylab.data.ParliamentFactory;
import org.texttechnologylab.data.ParliamentObject;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * As requested its again a single component that creates the speeches and speakers from the documents
 * Userd by the ParliamentService whenever it loads data from the database
 */
public class ParliamentFactory_Impl implements ParliamentFactory {

    /**
     * Creates a speaker from a entry
     * @param document
     * @return the speaker
     */
    @Override
    public Speaker getSpeaker(Document document) {
        return new Speaker_Impl(document);
    }
    /**
     * Creates a speech from a entry
     * @param document
     * @return the speech
     */
    @Override
    public Speech getSpeech(Document document) {

        return new Speech_Impl(document);
    }
}

