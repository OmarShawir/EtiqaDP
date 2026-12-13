package com.etiqa.dp.catalog.model;

/** Stored status. "Due soon" is not stored: it is computed from the renewal date (see Policy#getDisplayStatus). */
public enum PolicyStatus { ACTIVE, EXPIRED }
