package com.smartcampus.model;

import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.lang.annotation.*;

/** Marks a String field as a MongoDB ObjectId reference to another collection. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Field(targetType = FieldType.OBJECT_ID)
public @interface Ref {}
