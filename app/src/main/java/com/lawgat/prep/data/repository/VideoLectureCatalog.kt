package com.lawgat.prep.data.repository

import com.lawgat.prep.data.model.VideoLecture

/**
 * Pre-seeded Academy Video Lectures covering every topic across all 8 LAW-GAT subjects.
 * Uses embed-friendly demo YouTube videos out-of-the-box; Academy Admins can add, change,
 * or remove any unlisted YouTube lecture video per topic directly from the Admin Portal.
 */
object VideoLectureCatalog {

    // Verified embed-friendly public demo YouTube video IDs (no API key needed)
    private const val DEMO_YT_IFRAME = "https://www.youtube.com/watch?v=M7lc1UVf-VE"
    private const val DEMO_YT_BLENDER = "https://www.youtube.com/watch?v=aqz-KE-bpKQ"
    private const val DEMO_YT_SAMPLE_1 = "https://youtu.be/YE7VzlLtp-4"
    private const val DEMO_YT_SAMPLE_2 = "https://www.youtube.com/watch?v=LXb3EKWsInQ"
    private const val DEMO_YT_SAMPLE_3 = "https://youtu.be/ScMzIvxBSi4"

    val seedLectures: List<VideoLecture> = listOf(
        // ============================================================
        // 1. CONSTITUTIONAL LAW (const_law)
        // ============================================================
        VideoLecture(
            id = "vid_cl_01_1",
            topicId = "cl_01",
            subjectId = "const_law",
            title = "Preamble & Objectives Resolution (Art. 2A) Complete Briefing",
            youtubeUrlOrId = DEMO_YT_IFRAME,
            instructor = "Adv. Salman Qureshi",
            durationLabel = "18 min",
            description = "Detailed lecture on the Preamble of the 1973 Constitution, Objectives Resolution as a substantive provision under Article 2A, and Federal Parliamentary framework.",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_cl_01_2",
            topicId = "cl_01",
            subjectId = "const_law",
            title = "Art. 1–7 Principles of Policy & Basic Structure Doctrine",
            youtubeUrlOrId = DEMO_YT_SAMPLE_1,
            instructor = "Adv. Salman Qureshi",
            durationLabel = "14 min",
            description = "High-yield breakdown of Articles 1 to 7, Islamic provisions, and recurring LAW-GAT MCQs on Principles of Policy.",
            orderIndex = 2
        ),
        VideoLecture(
            id = "vid_cl_02_1",
            topicId = "cl_02",
            subjectId = "const_law",
            title = "Fundamental Rights (Articles 8–28) Masterclass",
            youtubeUrlOrId = DEMO_YT_BLENDER,
            instructor = "Prof. Ayesha Siddiqui",
            durationLabel = "24 min",
            description = "Deep dive into Art. 8 (Laws inconsistent with Fundamental Rights void), Art. 9 Security of Person, Art. 10-A Right to Fair Trial, and Art. 25 Equality.",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_cl_02_2",
            topicId = "cl_02",
            subjectId = "const_law",
            title = "Art. 19 Freedom of Speech & Art. 25 Case Law Review",
            youtubeUrlOrId = DEMO_YT_SAMPLE_3,
            instructor = "Prof. Ayesha Siddiqui",
            durationLabel = "16 min",
            description = "Exam-focused review of reasonable restrictions under Article 19 and leading Supreme Court precedents tested in LAW-GAT.",
            orderIndex = 2
        ),
        VideoLecture(
            id = "vid_const_judicature_1",
            topicId = "const_judicature",
            subjectId = "const_law",
            title = "Supreme Court Jurisdiction: Art. 184(3), 185 & 186",
            youtubeUrlOrId = DEMO_YT_SAMPLE_2,
            instructor = "Adv. Tariq Mahmood",
            durationLabel = "22 min",
            description = "Distinguishing Original Suo Motu Jurisdiction under Art. 184(3), Appellate Jurisdiction under Art. 185, and Advisory Reference under Art. 186.",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_const_judicature_2",
            topicId = "const_judicature",
            subjectId = "const_law",
            title = "High Court Writ Jurisdiction under Article 199",
            youtubeUrlOrId = DEMO_YT_IFRAME,
            instructor = "Adv. Tariq Mahmood",
            durationLabel = "20 min",
            description = "The 5 Constitutional Writs: Habeas Corpus, Mandamus, Prohibition, Quo Warranto, and Certiorari explained with aggrieved person standing.",
            orderIndex = 2
        ),
        VideoLecture(
            id = "vid_const_parliament_1",
            topicId = "const_parliament",
            subjectId = "const_law",
            title = "Majlis-e-Shoora (Parliament) & Legislative Procedure",
            youtubeUrlOrId = DEMO_YT_SAMPLE_1,
            instructor = "Adv. Salman Qureshi",
            durationLabel = "19 min",
            description = "Composition of National Assembly and Senate, Money Bills (Art. 73), Joint Sitting, and Presidential Ordinance power under Art. 89.",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_const_history_1",
            topicId = "const_history",
            subjectId = "const_law",
            title = "Constitutional History: 1935 Act to 1973 Constitution",
            youtubeUrlOrId = DEMO_YT_SAMPLE_3,
            instructor = "Prof. Ayesha Siddiqui",
            durationLabel = "21 min",
            description = "Chronological roadmap from Government of India Act 1935, Maulvi Tamizuddin Case, Dosso, Asma Jilani, to the 18th Constitutional Amendment.",
            orderIndex = 1
        ),

        // ============================================================
        // 2. CIVIL LAW — CPC 1908 (civil_law)
        // ============================================================
        VideoLecture(
            id = "vid_civil_cpc_jurisdiction_1",
            topicId = "civil_cpc_jurisdiction",
            subjectId = "civil_law",
            title = "CPC Sec. 9–12: Civil Courts Jurisdiction & Res Judicata",
            youtubeUrlOrId = DEMO_YT_IFRAME,
            instructor = "Barrister Hamza Raza",
            durationLabel = "26 min",
            description = "Complete walkthrough of Section 9 Suits of Civil Nature, Section 10 Res Sub-Judice, Section 11 Res Judicata (including Constructive Res Judicata), and Section 12(2).",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_civil_cpc_jurisdiction_2",
            topicId = "civil_cpc_jurisdiction",
            subjectId = "civil_law",
            title = "Place of Suing (Sec. 15–20) & Inherent Powers (Sec. 151)",
            youtubeUrlOrId = DEMO_YT_BLENDER,
            instructor = "Barrister Hamza Raza",
            durationLabel = "17 min",
            description = "Territorial & pecuniary jurisdiction rules for immovable property vs. personal suits, plus Section 151 inherent powers.",
            orderIndex = 2
        ),
        VideoLecture(
            id = "vid_civil_pleadings_1",
            topicId = "civil_pleadings",
            subjectId = "civil_law",
            title = "Pleadings, Plaint & Rejection of Plaint (Order 6 & 7)",
            youtubeUrlOrId = DEMO_YT_SAMPLE_2,
            instructor = "Barrister Hamza Raza",
            durationLabel = "23 min",
            description = "Order 6 Rule 17 Amendment of Pleadings, Order 7 Rule 10 Return vs. Order 7 Rule 11 Rejection of Plaint, and Order 8 Written Statement & Set-off.",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_civil_pleadings_2",
            topicId = "civil_pleadings",
            subjectId = "civil_law",
            title = "Order 39 Temporary Injunctions & Ex-Parte Decrees (Order 9)",
            youtubeUrlOrId = DEMO_YT_SAMPLE_1,
            instructor = "Adv. Kamran Sheikh",
            durationLabel = "19 min",
            description = "Three golden ingredients of temporary injunction and remedies against ex-parte decrees under Order 9 Rule 13.",
            orderIndex = 2
        ),
        VideoLecture(
            id = "vid_civil_cpc_appeals_1",
            topicId = "civil_cpc_appeals",
            subjectId = "civil_law",
            title = "Appeal (Sec. 96), Reference, Review (Sec. 114) & Revision (Sec. 115)",
            youtubeUrlOrId = DEMO_YT_SAMPLE_3,
            instructor = "Adv. Kamran Sheikh",
            durationLabel = "25 min",
            description = "Crystal-clear comparison table of First Appeal, Second Appeal (Sec. 100), Reference (Sec. 113), Review (Order 47), and High Court Revisional Jurisdiction (Sec. 115).",
            orderIndex = 1
        ),

        // ============================================================
        // 3. CRIMINAL LAW — PPC & CrPC (crim_law)
        // ============================================================
        VideoLecture(
            id = "vid_crim_ppc_exceptions_1",
            topicId = "crim_ppc_exceptions",
            subjectId = "crim_law",
            title = "PPC General Exceptions (Sec. 76–106): Defenses & Necessity",
            youtubeUrlOrId = DEMO_YT_BLENDER,
            instructor = "Adv. Farhan Gillani",
            durationLabel = "22 min",
            description = "Mistake of fact vs. law (Sec. 76/79), Infancy (Sec. 82–83), Insanity (Sec. 84 McNaughten Rule), Intoxication, and Right of Private Defense (Sec. 96–106).",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_crim_ppc_exceptions_2",
            topicId = "crim_ppc_exceptions",
            subjectId = "crim_law",
            title = "Qatl-i-Amd (Sec. 302) & Hurt Classifications Overview",
            youtubeUrlOrId = DEMO_YT_IFRAME,
            instructor = "Adv. Farhan Gillani",
            durationLabel = "18 min",
            description = "Qisas, Diyat, Tazir, Qatl-i-Shibh-i-Amd, and high-yield PPC MCQ traps for LAW-GAT.",
            orderIndex = 2
        ),
        VideoLecture(
            id = "vid_crim_crpc_fir_1",
            topicId = "crim_crpc_fir",
            subjectId = "crim_law",
            title = "CrPC Investigation: FIR (Sec. 154), 161 & 164 Statements",
            youtubeUrlOrId = DEMO_YT_SAMPLE_1,
            instructor = "Adv. Farhan Gillani",
            durationLabel = "20 min",
            description = "Procedure in cognizable vs non-cognizable cases (Sec. 154–155), Police Diary (Sec. 172), Challan (Sec. 173), and Magisterial Confessions (Sec. 164).",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_crim_crpc_bail_1",
            topicId = "crim_crpc_bail",
            subjectId = "crim_law",
            title = "Law of Bail in Pakistan: Sec. 496, 497 & 498 CrPC",
            youtubeUrlOrId = DEMO_YT_SAMPLE_2,
            instructor = "Adv. Nadia Bukhari",
            durationLabel = "24 min",
            description = "Bail in Bailable Offenses (Sec. 496), Non-Bailable & Further Inquiry (Sec. 497(2)), Pre-Arrest Protective Bail (Sec. 498), and Cancellation of Bail.",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_crim_crpc_bail_2",
            topicId = "crim_crpc_bail",
            subjectId = "crim_law",
            title = "High Court Inherent Powers under Section 561-A CrPC",
            youtubeUrlOrId = DEMO_YT_SAMPLE_3,
            instructor = "Adv. Nadia Bukhari",
            durationLabel = "15 min",
            description = "Quashment of FIR, abuse of process of court, and Section 22-A/22-B Ex-Officio Justice of Peace powers.",
            orderIndex = 2
        ),

        // ============================================================
        // 4. QANUN-E-SHAHADAT ORDER 1984 (qso_law)
        // ============================================================
        VideoLecture(
            id = "vid_qso_competency_1",
            topicId = "qso_competency",
            subjectId = "qso_law",
            title = "Competency of Witnesses (Art. 3) & Number of Witnesses (Art. 17)",
            youtubeUrlOrId = DEMO_YT_IFRAME,
            instructor = "Prof. Zafar Iqbal",
            durationLabel = "21 min",
            description = "Tazkiya-tul-Shahood, child witness competency, accomplice testimony (Art. 16), and financial vs Hudood witness thresholds under Article 17 QSO.",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_qso_relevancy_1",
            topicId = "qso_relevancy",
            subjectId = "qso_law",
            title = "Relevancy of Facts, Admissions & Confessions (Arts. 18–46)",
            youtubeUrlOrId = DEMO_YT_BLENDER,
            instructor = "Prof. Zafar Iqbal",
            durationLabel = "25 min",
            description = "Res Gestae (Art. 19), Admissions (Art. 30), Confession before Police inadmissibility (Art. 38–39), Discovery statement (Art. 40), and Dying Declaration (Art. 46).",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_qso_relevancy_2",
            topicId = "qso_relevancy",
            subjectId = "qso_law",
            title = "Expert Opinion (Art. 59) & Privileged Communications",
            youtubeUrlOrId = DEMO_YT_SAMPLE_1,
            instructor = "Prof. Zafar Iqbal",
            durationLabel = "16 min",
            description = "Forensic and handwriting experts under Art. 59 and spousal/professional privileges under Arts. 4–12.",
            orderIndex = 2
        ),
        VideoLecture(
            id = "vid_qso_proof_1",
            topicId = "qso_proof",
            subjectId = "qso_law",
            title = "Primary/Secondary Evidence, Burden of Proof & Estoppel (Arts. 70–129)",
            youtubeUrlOrId = DEMO_YT_SAMPLE_2,
            instructor = "Prof. Zafar Iqbal",
            durationLabel = "23 min",
            description = "Public vs Private documents (Arts. 85–86), Estoppel rule (Art. 114), Burden of Proof (Arts. 117–129), and Examination of Witnesses.",
            orderIndex = 1
        ),

        // ============================================================
        // 5. JURISPRUDENCE (jurisprudence)
        // ============================================================
        VideoLecture(
            id = "vid_juris_analytical_1",
            topicId = "juris_analytical",
            subjectId = "jurisprudence",
            title = "Schools of Jurisprudence: Austin, Salmond, Hart & Kelsen",
            youtubeUrlOrId = DEMO_YT_SAMPLE_3,
            instructor = "Dr. Mansoor Ali",
            durationLabel = "19 min",
            description = "Analytical Positivism (Command Theory of Sovereignty), Natural Law, Historical School (Savigny Volksgeist), and Pure Theory of Law.",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_juris_sources_1",
            topicId = "juris_sources",
            subjectId = "jurisprudence",
            title = "Sources of Law: Legislation, Precedent & Custom",
            youtubeUrlOrId = DEMO_YT_IFRAME,
            instructor = "Dr. Mansoor Ali",
            durationLabel = "18 min",
            description = "Supreme vs Subordinate Legislation, Stare Decisis, Ratio Decidendi vs Obiter Dicta, and legal concepts of Ownership & Possession.",
            orderIndex = 1
        ),

        // ============================================================
        // 6. ISLAMIC JURISPRUDENCE (islamic_juris)
        // ============================================================
        VideoLecture(
            id = "vid_islamic_sources_1",
            topicId = "islamic_sources",
            subjectId = "islamic_juris",
            title = "Usul al-Fiqh: Quran, Sunnah, Ijma & Qiyas",
            youtubeUrlOrId = DEMO_YT_BLENDER,
            instructor = "Dr. Bilal Hashmi",
            durationLabel = "20 min",
            description = "Four Primary Sources of Islamic Law, pillars of Qiyas (Asl, Far, Illat, Hukm), and Secondary Sources (Istihsan, Maslahah Mursalah, Urf).",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_islamic_schools_ijtihad_1",
            topicId = "islamic_schools_ijtihad",
            subjectId = "islamic_juris",
            title = "Sunni Schools of Thought, Hukm Shari & Ijtihad",
            youtubeUrlOrId = DEMO_YT_SAMPLE_1,
            instructor = "Dr. Bilal Hashmi",
            durationLabel = "17 min",
            description = "Methodology of Hanafi, Maliki, Shafi'i, and Hanbali schools, Ahkam Taklifi (Wajib, Mandub, Mubah, Makruh, Haram), and qualifications of a Mujtahid.",
            orderIndex = 1
        ),

        // ============================================================
        // 7. CONTRACT & TORTS (contract_torts)
        // ============================================================
        VideoLecture(
            id = "vid_contract_essentials_1",
            topicId = "contract_essentials",
            subjectId = "contract_torts",
            title = "Contract Act 1872: Offer, Acceptance & Free Consent",
            youtubeUrlOrId = DEMO_YT_SAMPLE_2,
            instructor = "Adv. Sana Tariq",
            durationLabel = "21 min",
            description = "Essentials of Section 10, Void vs Voidable agreements, Coercion, Undue Influence, Fraud, Misrepresentation, and Remedies for Breach (Sec. 73).",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_torts_behavior_1",
            topicId = "torts_behavior",
            subjectId = "contract_torts",
            title = "Law of Torts: Negligence, Strict Liability & Defamation",
            youtubeUrlOrId = DEMO_YT_SAMPLE_3,
            instructor = "Adv. Sana Tariq",
            durationLabel = "18 min",
            description = "Donoghue v. Stevenson Duty of Care, Rylands v. Fletcher Strict Liability, Vicarious Liability, Libel vs Slander, and General Defenses.",
            orderIndex = 1
        ),

        // ============================================================
        // 8. ENGLISH & GENERAL KNOWLEDGE / MAXIMS (english_gk)
        // ============================================================
        VideoLecture(
            id = "vid_english_maxims_1",
            topicId = "english_maxims",
            subjectId = "english_gk",
            title = "Top 30 High-Yield Latin Legal Maxims for LAW-GAT",
            youtubeUrlOrId = DEMO_YT_IFRAME,
            instructor = "Adv. Omar Farooq",
            durationLabel = "16 min",
            description = "Audi Alteram Partem, Nemo Judex in Causa Sua, Ubi Jus Ibi Remedium, Actus Non Facit Reum Nisi Mens Sit Rea, and Res Ipsa Loquitur explained.",
            orderIndex = 1
        ),
        VideoLecture(
            id = "vid_english_vocab_history_1",
            topicId = "english_vocab_history",
            subjectId = "english_gk",
            title = "Essential Legal Terminology & Judicial Vocabulary",
            youtubeUrlOrId = DEMO_YT_SAMPLE_1,
            instructor = "Adv. Omar Farooq",
            durationLabel = "15 min",
            description = "Precise legal meanings of Caveat Emptor, Sub Judice, Ultra Vires, Sine Die, Bona Fide, and recurring LAW-GAT English usage.",
            orderIndex = 1
        )
    )

    fun getSeedLecturesForTopic(topicId: String): List<VideoLecture> =
        seedLectures.filter { it.topicId == topicId }.sortedBy { it.orderIndex }
}
