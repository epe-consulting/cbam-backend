package com.cbam.backend.monitoringplan.model;

/** Origin of a plan value (user brief: distinguish the two kinds of prefill). */
public enum MpOrigin {
  /** "Preuzeto iz aplikacije": copied unchanged from a record in the app. */
  APP,
  /** "Prijedlog za potvrdu": derived or taken from an older plan / linked record; must be confirmed. */
  SUGGESTION,
  /** Entered or changed by the user in the plan. */
  USER
}
