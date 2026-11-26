/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Logs.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.logs.dto;

/**
 * Request object for keywords.
 * This class encapsulates the name and value of a keyword used in application operations.
 */
public class KeyWordsRequest {
    private String nameKeyWord;
    private String valueKeyWord;

    /**
     * Retrieves the name of the keyword.
     *
     * @return The name of the keyword.
     */
    public String getNameKeyWord(){
        return this.nameKeyWord;
    }

    /**
     * Sets the name of the keyword.
     *
     * @param nameKeyWord The name of the keyword to set.
     */
    public void setNameKeyWord(String nameKeyWord){
        this.nameKeyWord = nameKeyWord;
    }

    /**
     * Retrieves the value of the keyword.
     *
     * @return The value of the keyword.
     */
    public String getValueKeyWord(){
        return this.valueKeyWord;
    }

    /**
     * Sets the value of the keyword.
     *
     * @param valueKeyWord The value of the keyword to set.
     */
    public void setValueKeyWord(String valueKeyWord){
        this.valueKeyWord = valueKeyWord;
    }
}