package com.example.doodle.domain;

/**
 * Represents the status of a time slot.
 * <ul>
 *   <li>FREE: Indicates the slot is available for booking.</li>
 *   <li>BUSY: Indicates the slot is occupied by a meeting.</li>
 * </ul>
 */
public enum SlotStatus {
    /** The slot is available for booking. */
    FREE,

    /** The slot is occupied by a meeting. */
    BUSY
}