package com.lawgat.prep.config

/** Single source of truth for build-time feature/content flags (Phase 1).
 *  Later replaced by per-academy config from provisioning. */
object AppConfig {
    /** True while content is demo material. Banner removal requires
     *  academy-approved content imported + written approval recorded. */
    const val DEMO_CONTENT: Boolean = true

    const val DEMO_BANNER_TEXT: String =
        "DEMO VERSION — This content is for demonstration only. It is not official LAW-GAT material and has not been approved by the academy."

    /** In-app admin CMS is disabled in student builds. Academy administration
     *  lives in the authenticated web admin panel. Never enable via PIN. */
    const val ADMIN_UI_ENABLED: Boolean = false

    /** Backend (Supabase) not yet connected; auth/access-request submit
     *  must show an honest pending state, never fake success. */
    const val BACKEND_CONNECTED: Boolean = false
}
