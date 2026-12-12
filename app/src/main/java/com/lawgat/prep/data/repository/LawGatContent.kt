package com.lawgat.prep.data.repository

import com.lawgat.prep.data.model.*

object LawGatContent {
    val subjects: List<Subject> = listOf(
        Subject(
            id = "const_law",
            name = "Constitutional Law",
            weight = "10%",
            description = "Study of the Constitution of Pakistan 1973, fundamental rights, parliament, and judicature.",
            iconName = "balance",
            gradientStart = 0xFF1A365D, // Deep Navy Blue
            gradientEnd = 0xFF2B6CB0,    // Slate Blue
            topics = listOf(
                Topic(
                    id = "cl_01",
                    subjectId = "const_law",
                    title = "Preamble of the Constitution of Pakistan 1973",
                    overview = "The Preamble sets out the guiding principles and objectives of the Constitution, reflecting the ideology and aspirations of the state.",
                    keyConcepts = listOf(
                        "Sovereignty belongs to Allah alone; authority is a sacred trust",
                        "State shall exercise powers through chosen representatives",
                        "Principles of democracy, freedom, equality, tolerance and social justice as enunciated by Islam shall be fully observed",
                        "Muslims shall be enabled to order their lives per teachings of Quran and Sunnah",
                        "Adequate provisions for minorities to freely profess and practice their religions",
                        "Independence of judiciary shall be fully secured"
                    ),
                    importantSections = listOf(
                        SectionArticle("Preamble", "Definition", "An introductory statement in a constitution that explains the document's purpose and underlying philosophy."),
                        SectionArticle("Federation", "Definition", "A system of government in which power is divided between a central authority and constituent units (provinces).")
                    ),
                    examTips = listOf(
                        "Remember that sovereignty belongs to Allah Almighty alone, and authority is a sacred trust to be exercised within limits prescribed by Him.",
                        "Understand key provisions related to democracy, judiciary independence, and rights of minorities guaranteed in the Preamble."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "cl_mcq_01_1",
                            question = "According to the Preamble, sovereignty over the entire universe belongs to:",
                            options = listOf("The Parliament", "The People of Pakistan", "Almighty Allah", "The President"),
                            correctIndex = 2,
                            explanation = "The Preamble explicitly states sovereignty belongs to Allah Almighty alone, and authority is a sacred trust to be exercised within limits prescribed by Him."
                        ),
                        Mcq(
                            id = "cl_mcq_01_2",
                            question = "The Preamble guarantees minorities the right to:",
                            options = listOf("Hold government office only", "Freely profess and practice their religion", "Vote in elections only", "None of these"),
                            correctIndex = 1,
                            explanation = "The Preamble makes adequate provision for minorities to freely profess and practice their religions and develop their cultures."
                        ),
                        Mcq(
                            id = "cl_mcq_01_3",
                            question = "To whom is the state's authority delegated as a sacred trust within prescribed limits?",
                            options = listOf("The Prime Minister", "The People of Pakistan", "The Armed Forces", "The Judiciary"),
                            correctIndex = 1,
                            explanation = "The Preamble states: 'the authority to be exercised by the people of Pakistan within the limits prescribed by Him is a sacred trust'."
                        ),
                        Mcq(
                            id = "cl_mcq_01_4",
                            question = "Which system of government is envisaged by the Preamble of the 1973 Constitution?",
                            options = listOf("Unitary Form", "Provincial Autocracy", "Federal Democratic System", "Presidential System"),
                            correctIndex = 2,
                            explanation = "The Preamble declares that the territories now included in or in accession with Pakistan shall form a Federation wherein the units will be autonomous with such boundaries and limitations on their powers as may be prescribed."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "cl_pp_01_1",
                            question = "Whose thoughts/aspirations does the Objectives Resolution (Preamble) reflect as declared in 1949?",
                            year = "LAW-GAT 2021",
                            options = listOf("Mohammad Ali Jinnah", "Liaquat Ali Khan", "Allama Iqbal", "The First Constituent Assembly"),
                            correctIndex = 3,
                            explanation = "The Preamble embodies the Objectives Resolution adopted by the first Constituent Assembly of Pakistan in March 1949."
                        )
                    )
                ),
                Topic(
                    id = "cl_02",
                    subjectId = "const_law",
                    title = "Fundamental Rights (Articles 8-28)",
                    overview = "Fundamental Rights are basic human rights guaranteed to citizens, enforceable through courts, forming Part II Chapter 1 of the Constitution.",
                    keyConcepts = listOf(
                        "Article 8: Any law inconsistent with Fundamental Rights is void to the extent of inconsistency",
                        "Article 9: Security of person - no person shall be deprived of life or liberty save in accordance with law",
                        "Article 10: Safeguards against arrest and detention",
                        "Article 10-A: Right to fair trial (added via 18th Amendment in 2010)",
                        "Article 19: Freedom of speech",
                        "Article 25: Equality of citizens before law",
                        "Article 25-A: Right to free compulsory education"
                    ),
                    importantSections = listOf(
                        SectionArticle("Article 8", "Laws inconsistent with Fundamental Rights void", "Any law, or any custom having force of law, in so far as it is inconsistent with Fundamental Rights, shall be void."),
                        SectionArticle("Article 9", "Security of person", "No person shall be deprived of life or liberty save in accordance with law."),
                        SectionArticle("Article 10-A", "Right to fair trial", "For determination of civil rights/obligations or any criminal charge, a person is entitled to a fair trial & due process."),
                        SectionArticle("Article 25", "Equality of citizens", "All citizens are equal before law and are entitled to equal protection of law."),
                        SectionArticle("Fundamental Rights", "Definition", "Basic rights guaranteed under the Constitution which are justiciable, meaning courts can enforce them."),
                        SectionArticle("Writ Jurisdiction", "Definition", "Power of High Courts under Article 199 to issue orders for enforcement of Fundamental Rights.")
                    ),
                    examTips = listOf(
                        "Study the core concept of Justiciability where individual rights can be enforced via writ petitions under Article 199.",
                        "Remember that Article 10-A (Right to Fair Trial) was introduced via the 18th Constitutional Amendment in 2010. This is a highly repeated LAW-GAT question."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "cl_mcq_02_1",
                            question = "Which Article of the Constitution deals with Equality of Citizens?",
                            options = listOf("Article 9", "Article 14", "Article 25", "Article 19"),
                            correctIndex = 2,
                            explanation = "Article 25 guarantees that all citizens are equal before law and entitled to equal protection of law."
                        ),
                        Mcq(
                            id = "cl_mcq_02_2",
                            question = "Under Article 8, a law inconsistent with Fundamental Rights is:",
                            options = listOf("Suspended for one year", "Void to the extent of inconsistency", "Sent to Parliament for review", "Automatically amended"),
                            correctIndex = 1,
                            explanation = "Article 8 declares that any law, or any custom/usage having force of law, in so far as it is inconsistent with Fundamental Rights, shall be void."
                        ),
                        Mcq(
                            id = "mcq_const_fr_1",
                            question = "Under which Article of the 1973 Constitution is the 'Right to Fair Trial' guaranteed?",
                            options = listOf("Article 9", "Article 10", "Article 10-A", "Article 14"),
                            correctIndex = 2,
                            explanation = "Article 10-A was inserted through the 18th Constitutional Amendment to explicitly guarantee the right to a fair trial and due process."
                        ),
                        Mcq(
                            id = "mcq_const_fr_2",
                            question = "What is the status of any law that is inconsistent with the Fundamental Rights guaranteed under the 1973 Constitution?",
                            options = listOf("Suspended", "Void to the extent of inconsistency", "Partially valid", "Amendable only by a 3/4th majority"),
                            correctIndex = 1,
                            explanation = "According to Article 8(1) of the Constitution, any law that is inconsistent with or in derogation of fundamental rights shall, to the extent of such inconsistency, be void."
                        ),
                        Mcq(
                            id = "cl_mcq_02_5",
                            question = "Article 25-A of the Constitution obligates the State to provide free and compulsory education to all children of the age:",
                            options = listOf("Five to sixteen years", "Seven to fourteen years", "Six to twelve years", "Under ten years"),
                            correctIndex = 0,
                            explanation = "Article 25-A, introduced by the 18th Amendment, mandates the State to provide free and compulsory education to all children of the age of five to sixteen years."
                        ),
                        Mcq(
                            id = "cl_mcq_02_6",
                            question = "Article 12 of the Constitution of Pakistan guarantees safeguard against:",
                            options = listOf("Unlawful double jeopardy", "Retrospective punishment", "Arrest and detention without reason", "Under-payment of labor"),
                            correctIndex = 1,
                            explanation = "Article 12 deals with protection against retrospective punishment, meaning no law shall authorize punishment for an act that was not punishable when committed."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_const_fr_1",
                            question = "Which article of the Constitution of Pakistan guarantees freedom of movement?",
                            year = "LAW-GAT 2023",
                            options = listOf("Article 15", "Article 16", "Article 17", "Article 18"),
                            correctIndex = 0,
                            explanation = "Article 15 guarantees every citizen the right to remain in, enter, and move freely throughout Pakistan."
                        ),
                        PastPaperQuestion(
                            id = "pp_const_fr_2",
                            question = "The protection against double punishment and self-incrimination is guaranteed in which Article?",
                            year = "LAW-GAT 2022",
                            options = listOf("Article 11", "Article 13", "Article 14", "Article 15"),
                            correctIndex = 1,
                            explanation = "Article 13 protects citizens against double punishment (double jeopardy) and from being compelled to be a witness against himself (self-incrimination)."
                        )
                    )
                ),
                Topic(
                    id = "const_judicature",
                    subjectId = "const_law",
                    title = "The Judicature & Supreme Court",
                    overview = "The Judicature (Part VII of the Constitution) establishes the judicial hierarchy in Pakistan. It details the setup, powers, and jurisdictions of the Supreme Court of Pakistan, the High Courts of each province, the Federal Shariat Court, and subordinate courts.",
                    keyConcepts = listOf(
                        "Separation of Judiciary: Constitutionally mandated separation of the judiciary from the executive (Article 175(3)).",
                        "Original Jurisdiction: Supreme Court's power to address matters of public importance regarding public fundamental rights (Article 184(3)).",
                        "Appellate and Advisory Jurisdictions (Articles 185 and 186)."
                    ),
                    importantSections = listOf(
                        SectionArticle("Article 175", "Establishment and jurisdiction of Courts", "There shall be a Supreme Court of Pakistan, a High Court for each Province, and such other courts as may be established by law."),
                        SectionArticle("Article 184(3)", "Original Jurisdiction of Supreme Court", "Provides the SC suo-motu powers and jurisdiction to enforce fundamental rights on public importance matters."),
                        SectionArticle("Article 199", "Jurisdiction of High Courts", "Empowers High Courts to issue writs (Habeas Corpus, Mandamus, Prohibition, Quo Warranto, Certiorari).")
                    ),
                    examTips = listOf(
                        "Do not confuse Article 184(3) with Article 199. Supreme Court exercise original jurisdiction under 184(3), whereas provincial High Courts exercise writ jurisdiction under Article 199.",
                        "Commit to memory: Advisory jurisdiction of the Supreme Court is invoked by the President under Article 186."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_const_jud_1",
                            question = "Under which Article of the Constitution can the President of Pakistan seek the advisory opinion of the Supreme Court?",
                            options = listOf("Article 184", "Article 185", "Article 186", "Article 187"),
                            correctIndex = 2,
                            explanation = "Article 186 gives the President powers to refer any question of law of public importance to the Supreme Court for its advisory opinion."
                        ),
                        Mcq(
                            id = "mcq_const_jud_2",
                            question = "The minimum age limit specified for the appointment of a Judge of the Supreme Court under the Constitution is:",
                            options = listOf("40 years", "45 years", "None (determined by practice)", "50 years"),
                            correctIndex = 2,
                            explanation = "The Constitution of Pakistan specifies eligibility criteria (e.g. 15 years practice as advocate of a High Court, or 5 years as High Court judge) under Article 177, but does not state a minimum numerical age limit."
                        ),
                        Mcq(
                            id = "mcq_const_jud_3",
                            question = "The Federal Shariat Court consists of how many Muslim judges, including the Chief Justice?",
                            options = listOf("Not more than 5", "Not more than 8", "Exactly 10", "Not more than 12"),
                            correctIndex = 1,
                            explanation = "Article 203C of the Constitution states that the Federal Shariat Court shall consist of not more than eight Muslim Judges, including the Chief Justice, appointed by the President."
                        ),
                        Mcq(
                            id = "mcq_const_jud_4",
                            question = "Under which Article of the Constitution are all executive and judicial authorities in Pakistan bound to act in aid of the Supreme Court?",
                            options = listOf("Article 188", "Article 189", "Article 190", "Article 191"),
                            correctIndex = 2,
                            explanation = "According to Article 190, all executive and judicial authorities throughout Pakistan shall act in aid of the Supreme Court."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_const_jud_1",
                            question = "Which Article of the Constitution deals with the original jurisdiction of the Supreme Court of Pakistan?",
                            year = "LAW-GAT 2022",
                            options = listOf("Article 184", "Article 184(3)", "Article 185", "Article 199"),
                            correctIndex = 1,
                            explanation = "Article 184(3) specifically grants original jurisdiction to the Supreme Court on matters of public importance with reference to enforcement of Fundamental Rights."
                        ),
                        PastPaperQuestion(
                            id = "pp_const_jud_2",
                            question = "What is the retirement age of a Judge of the High Court in Pakistan?",
                            year = "LAW-GAT 2023",
                            options = listOf("60 years", "62 years", "65 years", "68 years"),
                            correctIndex = 1,
                            explanation = "Under Article 195 of the Constitution, a Judge of a High Court shall hold office until he attains the age of sixty-two years (unless he sooner resigns or is removed)."
                        )
                    )
                ),
                Topic(
                    id = "const_parliament",
                    subjectId = "const_law",
                    title = "The Parliament (Majlis-e-Shoora) & Legislative Procedures",
                    overview = "The Federal Legislature of Pakistan (Part III Chapter 2) is bicameral, consisting of the President, the National Assembly, and the Senate. Understanding the composition, terms, and the process of lawmaking is highly tested.",
                    keyConcepts = listOf(
                        "Article 50: Parliament consists of the President, National Assembly, and Senate.",
                        "Article 51 & 59: National Assembly (proportional representation, 5-year term) & Senate (equal provincial representation, 6-year term with half retiring every 3 years).",
                        "Article 70: Introduction and passing of Bills (other than Money Bills) in either House.",
                        "Article 73: Money Bills originate exclusively in the National Assembly."
                    ),
                    importantSections = listOf(
                        SectionArticle("Article 50", "Majlis-e-Shoora (Parliament)", "There shall be a Majlis-e-Shoora (Parliament) of Pakistan consisting of the President and two Houses to be known respectively as the National Assembly and the Senate."),
                        SectionArticle("Article 73", "Procedure in respect of Money Bills", "A Money Bill shall originate in the National Assembly and, after it has been passed by the Assembly, shall, without being sent to the Senate, be presented to the President for assent.")
                    ),
                    examTips = listOf(
                        "Money Bills (Article 73) never go to the Senate for passing; they are passed by the National Assembly and directly signed by the President.",
                        "Senate is a continuous legislative body, which cannot be dissolved. Senators serve a 6-year term."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_const_parl_1",
                            question = "According to Article 50 of the Constitution, the Majlis-e-Shoora (Parliament) of Pakistan consists of:",
                            options = listOf("National Assembly and Senate", "The President, National Assembly, and Senate", "The Prime Minister and Cabinet", "National Assembly only"),
                            correctIndex = 1,
                            explanation = "Article 50 explicitly states that Parliament consists of the President and the two Houses (National Assembly and Senate)."
                        ),
                        Mcq(
                            id = "mcq_const_parl_2",
                            question = "A Money Bill can originate in which House of the Parliament?",
                            options = listOf("The Senate only", "The National Assembly only", "Either House of Parliament", "Joint Sitting only"),
                            correctIndex = 1,
                            explanation = "Under Article 73, a Money Bill must originate exclusively in the National Assembly and is presented directly to the President for assent without being sent to the Senate."
                        ),
                        Mcq(
                            id = "mcq_const_parl_3",
                            question = "What is the quorum of the National Assembly session under the 1973 Constitution?",
                            options = listOf("One-third of total membership", "One-fourth of total membership", "One-half of total membership", "Forty members"),
                            correctIndex = 1,
                            explanation = "As per Article 55(2) of the Constitution, if at any time during a meeting of the National Assembly the attention of the person presiding is drawn to the fact that less than one-fourth of the total membership is present, he shall adjourn or suspend the session."
                        ),
                        Mcq(
                            id = "mcq_const_parl_4",
                            question = "Who acts as the President of Pakistan when the office of President becomes vacant or the President is absent?",
                            options = listOf("The Prime Minister", "The Speaker of National Assembly", "The Chairman of Senate", "The Chief Justice of Pakistan"),
                            correctIndex = 2,
                            explanation = "According to Article 49 of the Constitution of Pakistan, the Chairman of the Senate acts as President (and if he is unable, the Speaker of the National Assembly shall act as President)."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_const_parl_1",
                            question = "What is the constitutional term of the Senate of Pakistan?",
                            year = "LAW-GAT 2023",
                            options = listOf("3 years", "5 years", "6 years", "Permanent without term"),
                            correctIndex = 2,
                            explanation = "Individual Senators serve a term of 6 years, with half of them retiring every 3 years. The Senate itself is not subject to dissolution."
                        ),
                        PastPaperQuestion(
                            id = "pp_const_parl_2",
                            question = "How many days run must the National Assembly execute within a single calendar year under the Constitution?",
                            year = "LAW-GAT 2022",
                            options = listOf("At least 100 days", "At least 120 days", "At least 130 days", "At least 150 days"),
                            correctIndex = 2,
                            explanation = "According to Article 54(2), the National Assembly must meet for at least 130 working days in each year."
                        )
                    )
                ),
                Topic(
                    id = "const_history",
                    subjectId = "const_law",
                    title = "Constitutional History of Pakistan",
                    overview = "Covers the landmark legal cases, primary historical acts, and shifts that defined Pakistan's judicial and constitutional evolution.",
                    keyConcepts = listOf(
                        "Maulvi Tamizuddin Khan Case (1955): Dissolution of First Constituent Assembly and Doctrine of Necessity.",
                        "State v. Dosso (1958): Validation of Martial Law on Kelsen's Pure Theory of Law (Successful Revolution theory).",
                        "Asma Jilani v. Government of Punjab (1972): Usurper declaration of Yahya Khan, discarding Dosso doctrine.",
                        "Nusrat Bhutto Case (1977) & Zafar Ali Shah Case (2000): Validation of military takeovers under absolute necessity."
                    ),
                    importantSections = listOf(
                        SectionArticle("Objectives Resolution", "March 12, 1949", "The foundational document laying down the future Islamic democratic frame of Pakistan."),
                        SectionArticle("Doctrine of Necessity", "Judicially defined", "A legal defense allowing extra-constitutional measures to preserve the state in severe political crises.")
                    ),
                    examTips = fontendDesignTips(),
                    mcqs = listOf(
                        Mcq(
                            id = "cl_hist_mcq_1",
                            question = "In which landmark case did the Supreme Court of Pakistan first apply the controversial 'Doctrine of State Necessity'?",
                            options = listOf("Asma Jilani Case", "Maulvi Tamizuddin Khan Case", "Federation of Pakistan v. Nusrat Bhutto", "State v. Dosso"),
                            correctIndex = 1,
                            explanation = "The Federal Court, led by Chief Justice Muhammad Munir, validated the Governor General's dissolution of the Constituent Assembly in Maulvi Tamizuddin's case (1955) using the Doctrine of Necessity."
                        ),
                        Mcq(
                            id = "cl_hist_mcq_2",
                            question = "Which Supreme Court case explicitly overrode and discarded the 'State v. Dosso' doctrine, declaring martial law usurping and invalid?",
                            options = listOf("Begum Nusrat Bhutto Case", "Al-Jehad Trust Case", "Asma Jilani Case", "Zafar Ali Shah Case"),
                            correctIndex = 2,
                            explanation = "In the Asma Jilani case (1972), the Supreme Court declared Gen. Yahya Khan's martial law as illegal and declared him a 'usurper', explicitly overruling the Dosso decision."
                        ),
                        Mcq(
                            id = "cl_hist_mcq_3",
                            question = "The famous 'Al-Jehad Trust Case' (1996) is primarily known as:",
                            options = listOf("The Land Reforms Case", "The Judges Case (regarding appointments and independence)", "The Dissolution of Parliament Case", "The Regional Autonomy Case"),
                            correctIndex = 1,
                            explanation = "The Al-Jehad Trust v. Federation of Pakistan (1996) case is widely known as the 'Judges Case', which established the primacy of the consultation of the Chief Justice in judicial appointments."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "cl_hist_pp_1",
                            question = "The first Constitution of Pakistan was enacted and implemented on:",
                            year = "LAW-GAT 2023",
                            options = listOf("14th August 1947", "23rd March 1956", "8th June 1962", "14th August 1973"),
                            correctIndex = 1,
                            explanation = "The first Constitution of Pakistan was passed and promulgated on 23rd March 1956, establishing Pakistan as an Islamic Republic."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "civil_law",
            name = "Civil Law (CPC)",
            weight = "20%",
            description = "Detailed principles of the Code of Civil Procedure (CPC) 1908, trial procedures, suits, and jurisdiction.",
            iconName = "gavel",
            gradientStart = 0xFF744210, // Dark Amber/Gold
            gradientEnd = 0xFFB7791F,    // Warm Orange/Gold
            topics = listOf(
                Topic(
                    id = "civil_cpc_jurisdiction",
                    subjectId = "civil_law",
                    title = "Code of Civil Procedure: Suits & Jurisdictions",
                    overview = "Section 9 of the CPC establishes that civil courts have jurisdiction to try all suits of a civil nature, excepting suits of which their cognizance is either expressly or impliedly barred. Understanding res-subjudice (Section 10) and res-judicata (Section 11) is essential for practicing civil lawyers.",
                    keyConcepts = listOf(
                        "Section 9: Civil courts can try all civil suits unless barred.",
                        "Section 10 (Stay of Suit / Res Sub-Judice): Courts cannot proceed with trial of any suit in which the matter in issue is directly and substantially in issue in a previously instituted suit.",
                        "Section 11 (Res Judicata): Prevents multiple trials for the same cause of action between the same parties once decided.",
                        "Pecuniary Jurisdiction: Power of court to hear cases based on monetary valuation."
                    ),
                    importantSections = listOf(
                        SectionArticle("Section 9", "Courts to try all civil suits unless barred", "The Courts shall have jurisdiction to try all suits of a civil nature excepting suits of which their cognizance is either expressly or impliedly barred."),
                        SectionArticle("Section 10", "Stay of Suit (Res Sub-Judice)", "No Court shall proceed with the trial of any suit in which the matter in issue is also directly and substantially in issue in a previously instituted suit between the same parties."),
                        SectionArticle("Section 11", "Res Judicata", "No Court shall try any suit or issue in which the matter directly and substantially in issue has been directly and substantially in issue in a former suit between the same parties.")
                    ),
                    examTips = listOf(
                        "Res Judicata (Section 11) bars the *trial* of a subsequent suit. Res Sub-Judice (Section 10) bars the *proceeding* of a subsequent suit while the former is pending.",
                        "Make sure to read the explanations of Section 11, especially constructive res judicata (Explanation IV)."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_civil_juris_1",
                            question = "Which section of the Civil Procedure Code 1908 deals with 'Res Judicata'?",
                            options = listOf("Section 10", "Section 11", "Section 12", "Section 15"),
                            correctIndex = 1,
                            explanation = "Section 11 of the CPC contains the doctrine of Res Judicata, which bars subsequent trials of the same dispute once adjudicated."
                        ),
                        Mcq(
                            id = "mcq_civil_juris_2",
                            question = "Section 10 of the CPC 1908 relates to:",
                            options = listOf("Bar of suit", "Stay of suit (Res Sub-Judice)", "Amendment of pleadings", "Summon of witnesses"),
                            correctIndex = 1,
                            explanation = "Section 10 of the CPC deals with the stay of civil suits (Res Sub-Judice) when the same matter is pending in another competent court."
                        ),
                        Mcq(
                            id = "mcq_civil_juris_3",
                            question = "Which explanation of Section 11 of the CPC deals with 'Constructive Res Judicata'?",
                            options = listOf("Explanation I", "Explanation IV", "Explanation VI", "Explanation VIII"),
                            correctIndex = 1,
                            explanation = "Explanation IV to Section 11 lays down 'Constructive Res Judicata', which covers matters which might and ought to have been made a ground of defense or attack in the former suit."
                        ),
                        Mcq(
                            id = "mcq_civil_juris_4",
                            question = "According to Section 16 of the CPC, suits regarding immovable property must be instituted in the court within whose local limits dynamic of:",
                            options = listOf("The defendant resides", "The property is situate", "The cause of action arose", "The plaintiff resides"),
                            correctIndex = 1,
                            explanation = "Section 16 mandate that suits for recovery, partition, foreclosure, sale or redemption of immovable property shall be instituted in the court within whose local limits the property is situate."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_civil_juris_1",
                            question = "Under Section 12(2) of the CPC, a person can challenge a decree on which grounds?",
                            year = "LAW-GAT 2023",
                            options = listOf("Error of facts", "Fraud, misrepresentation or want of jurisdiction", "Hardship", "Typographical mistake"),
                            correctIndex = 1,
                            explanation = "Section 12(2) CPC allows challenging a validity of a judgment, decree, or order on plea of fraud, misrepresentation, or want of jurisdiction."
                        ),
                        PastPaperQuestion(
                            id = "pp_civil_juris_2",
                            question = "As per Section 20 of the CPC, every suit shall be instituted in a court within local limits of whose jurisdiction what occurs?",
                            year = "LAW-GAT 2022",
                            options = listOf("Subject matter is situated", "The cause of action arises, wholly or in part", "Plaintiff resides", "None of these"),
                            correctIndex = 1,
                            explanation = "Section 20 allows instituting suits in courts where the defendant resides/carries on business or the cause of action arises, wholly or in part."
                        )
                    )
                ),
                Topic(
                    id = "civil_pleadings",
                    subjectId = "civil_law",
                    title = "Pleadings, Plaint & Written Statements",
                    overview = "Order VI, VII, and VIII of the CPC define how civil cases are brought before a court. Order VI dictates the general rules of pleadings (plaint and written statement). Order VII regulates 'Plaint' (submitted by the plaintiff) and Order VIII regulates 'Written Statement' (submitted by the defendant).",
                    keyConcepts = listOf(
                        "Rules of Pleadings: Pleadings must state facts, not law, and must state material facts only (Order 6 Rule 2).",
                        "Amendment of Pleadings: High powers of courts to grant amendments to pleadings 'at any stage' of proceedings (Order 6 Rule 17).",
                        "Rejection of Plaint (Order 7 Rule 11): Essential grounds on which a plaint can be dismissed at the threshold."
                    ),
                    importantSections = listOf(
                        SectionArticle("Order VI Rule 2", "Pleading to state material facts and not law", "Every pleading shall contain, and contain only, a statement in a concise form of the material facts on which the party pleading relies... but not the evidence."),
                        SectionArticle("Order VI Rule 17", "Amendment of Pleadings", "The Court may at any stage of the proceedings allow either party to alter or amend his pleadings in such manner and on such terms as may be just."),
                        SectionArticle("Order VII Rule 11", "Rejection of Plaint", "The plaint shall be rejected in four major cases: where it does not disclose a cause of action, where the relief claimed is undervalued, where it is insufficiently stamped, or where the suit is barred by any law.")
                    ),
                    examTips = listOf(
                        "Order VII Rule 11 is incredibly popular in exams. Learn the 4 basic grounds of rejection of plaint (A, B, C, D) by heart.",
                        "Recognize that an amendment of pleadings (Order 6, Rule 17) can be allowed 'at any stage' before key trials start, unless it changes the nature of the suit."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_civil_plead_1",
                            question = "Which Order and Rule of the CPC 1908 deals with the rejection of a plaint?",
                            options = listOf("Order VII Rule 10", "Order VII Rule 11", "Order VIII Rule 1", "Order VI Rule 17"),
                            correctIndex = 1,
                            explanation = "Order VII Rule 11 mandates civil courts to reject a plaint if it lacks a cause of action, or is barred by law, undervalued, or unstamped."
                        ),
                        Mcq(
                            id = "mcq_civil_plead_2",
                            question = "What form of action is taken on a Plaint under Order VII Rule 10 if a court finds it lacks territorial or pecuniary jurisdiction?",
                            options = listOf("Rejection of Plaint", "Dismissal of Suit", "Return of Plaint", "Adjournment of Suit"),
                            correctIndex = 2,
                            explanation = "Order VII Rule 10 mandates that the plaint shall at any stage of the suit be returned to be presented to the court in which the suit should have been instituted."
                        ),
                        Mcq(
                            id = "mcq_civil_plead_3",
                            question = "Under Order VIII, Rule 1 of the CPC, the defendant is required to present a written statement of his defense within:",
                            options = listOf("15 days from summons", "30 days from summons", "60 days from summons", "No statutory days range is specified"),
                            correctIndex = 1,
                            explanation = "Under Order VIII, Rule 1, a defendant shall present a written statement of his defense within thirty days from the service of summons on him."
                        ),
                        Mcq(
                            id = "mcq_civil_plead_4",
                            question = "Which rule of Order VI CPC requires that pleadings must state material facts only and not the evidence?",
                            options = listOf("Rule 1", "Rule 2", "Rule 4", "Rule 17"),
                            correctIndex = 1,
                            explanation = "Order VI Rule 2 specifically provides that every pleading shall contain, and contain only, a statement in concise form of the material facts on which the party relies, but not the evidence by which they are to be proved."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_civil_plead_1",
                            question = "Under the CPC, 'Pleading' means:",
                            year = "LAW-GAT 2021",
                            options = listOf("Plaint only", "Written Statement only", "Plaint or Written Statement", "Evidence in written form"),
                            correctIndex = 2,
                            explanation = "According to Order VI, Rule 1 of the CPC, 'pleading' shall mean plaint or written statement."
                        ),
                        PastPaperQuestion(
                            id = "pp_civil_plead_2",
                            question = "Under Order VI Rule 17, the court can allow amendment of pleadings at:",
                            year = "LAW-GAT 2023",
                            options = listOf("The initial stage only", "The appellate stage only", "Any stage of the proceedings", "Before framing of issues only"),
                            correctIndex = 2,
                            explanation = "Order VI Rule 17 states that the court may 'at any stage of the proceedings' allow either party to alter or amend private pleadings."
                        )
                    )
                ),
                Topic(
                    id = "civil_cpc_appeals",
                    subjectId = "civil_law",
                    title = "Appeals, Reference, Review and Revision",
                    overview = "The Civil Procedure Code provides comprehensive recourse against court decrees and orders. Sections 96 to 108 lay down laws for Appeals from original and appellate decrees. Reference (Section 113), Review (Section 114) and Revision (Section 115) represent higher judicial review remedies.",
                    keyConcepts = listOf(
                        "Section 96: Appeal lies from every decree passed by any court exercising original jurisdiction.",
                        "Section 113 (Reference): Subordinate court requests High Court's opinion on a question of law or validity of any Act/Ordinance.",
                        "Section 114 (Review): An application to the same court that passed the judgment to re-examine its own decision under specific circumstances.",
                        "Section 115 (Revision): High Court correcting jurisdictional errors of subordinate courts where no appeal lies."
                    ),
                    importantSections = listOf(
                        SectionArticle("Section 96", "Appeal from original decree", "Save where otherwise expressly provided in the body of this Code or by any other law for the time being in force, an appeal shall lie from every decree passed by any Court exercising original jurisdiction to the Court authorized to hear appeals from the decisions of such Court."),
                        SectionArticle("Section 114", "Review", "Any person considering himself aggrieved by a decree or order... may apply for a review of judgment to the Court which passed the decree or made the order, and the Court may make such order thereon as it thinks fit."),
                        SectionArticle("Section 115", "Revision", "The High Court may call for the record of any case which has been decided by any Court subordinate to such High Court and in which no appeal lies thereto, and correct jurisdictional errors.")
                    ),
                    examTips = listOf(
                        "Review (Section 114) is made to the exact SAME court that passed the decision.",
                        "Revision (Section 115) is made strictly to the High Court, and only where no appeal lies.",
                        "Reference (Section 113) is sent by the trial court to the High Court before finalizing the case."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_civil_appeals_1",
                            question = "Under Section 114 of the CPC 1908, an application for 'Review' of a judgment lies with:",
                            options = listOf("The High Court only", "The Supreme Court", "The same court which passed the decree or order", "The District Judge"),
                            correctIndex = 2,
                            explanation = "A key attribute of a Review (Section 114 / Order XLVII) is that it is submitted to the same court that passed the original judgment/decree."
                        ),
                        Mcq(
                            id = "mcq_civil_appeals_2",
                            question = "Section 115 of the Civil Procedure Code 1908 specifically deals with which of the following?",
                            options = listOf("Review Of Judgment", "Reference To High Court", "Revision", "Second Appeal"),
                            correctIndex = 2,
                            explanation = "Section 115 of the CPC empowers the provincial High Court with revisional jurisdiction to inspect subordinate court records."
                        ),
                        Mcq(
                            id = "mcq_civil_appeals_3",
                            question = "An appeal from an original decree passed ex-parte is:",
                            options = listOf("Prohibited under CPC", "Allowed under Section 96(2)", "Requires revision instead of appeal", "None of these"),
                            correctIndex = 1,
                            explanation = "Section 96(2) explicitly states that an appeal may lie from an original decree passed ex-parte."
                        ),
                        Mcq(
                            id = "mcq_civil_appeals_4",
                            question = "Which section of the CPC states that no second appeal shall lie from any decree where the subject matter of the original suit for recovery of money does not exceed a specified amount?",
                            options = listOf("Section 100", "Section 101", "Section 102", "Section 104"),
                            correctIndex = 2,
                            explanation = "Section 102 CPC states that no second appeal shall lie in any suit of the nature cognizable by Courts of Small Causes, when the amount or value of the subject-matter of original suit does not exceed Rs. 250,000 (as amended)."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_civil_appeals_1",
                            question = "Under Section 113 of the CPC, who makes a Reference to the High Court?",
                            year = "LAW-GAT 2022",
                            options = listOf("The Plaintiff", "The Defendant", "Subordinate Court", "The Advocate General"),
                            correctIndex = 2,
                            explanation = "Under Section 113, a subordinate court makes a Reference to the High Court to seek its opinion on any question of validity/jurisdiction."
                        ),
                        PastPaperQuestion(
                            id = "pp_civil_appeals_2",
                            question = "Within how many days must an application for Revision under Section 115 to the High Court typically be made?",
                            year = "LAW-GAT 2023",
                            options = listOf("30 days", "60 days", "90 days", "120 days"),
                            correctIndex = 2,
                            explanation = "An application for revision under Section 115 CPC must be made within 90 days from the date of the decision of the subordinate court."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "crim_law",
            name = "Criminal Law (PPC & CrPC)",
            weight = "20%",
            description = "Overview of the Pakistan Penal Code (PPC) 1860 and Code of Criminal Procedure (CrPC) 1898.",
            iconName = "shield",
            gradientStart = 0xFF742A2A, // Dark Red/Crimson
            gradientEnd = 0xFFC53030,    // Bright Crimson
            topics = listOf(
                Topic(
                    id = "crim_ppc_exceptions",
                    subjectId = "crim_law",
                    title = "PPC: General Exceptions (Sec 76-106)",
                    overview = "Chapter IV of the Pakistan Penal Code (PPC) 1860 contains general exceptions. Any act which would normally be an offence is not an offence if it falls under any of these general exceptions, such as private defense, insanity, infancy, mistake of fact (not law), or accident.",
                    keyConcepts = listOf(
                        "Mistake of Fact vs Mistake of Law: Mistake of fact is excusable (Sec 76, 79), mistake of law is not.",
                        "Infancy: Act of a child under 7 is never an offence (doli incapax) (Sec 82). Act of child between 7-12 of immature understanding is exempt (Sec 83).",
                        "Insanity: Act of a person of unsound mind is exempt (Sec 84 - Mc'Naughten Rule).",
                        "Right of Private Defence (Sec 96-106): Right to defend body and property. Can extend to causing death under certain extreme threats (Sec 100, 103)."
                    ),
                    importantSections = listOf(
                        SectionArticle("Section 82", "Act of a child under seven years of age", "Nothing is an offence which is done by a child under seven years of age."),
                        SectionArticle("Section 84", "Act of a person of unsound mind", "Nothing is an offence which is done by a person who, at the time of doing it... is incapable of knowing the nature of the act, or that he is doing what is wrong or contrary to law."),
                        SectionArticle("Section 96", "Things done in private defence", "Nothing is an offence which is done in the exercise of the right of private defence.")
                    ),
                    examTips = listOf(
                        "Section 82 is absolute: A child under 7 years is completely immune from criminal liability. No proof of intellect is required.",
                        "Be clear on private defence: Section 99 lists restrictions. The defense must be proportional and cannot be used when public authorities are approachable."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_crim_ppc_1",
                            question = "According to Section 82 of the Pakistan Penal Code, an act of a child is not an offence if the child is under which age?",
                            options = listOf("7 years", "10 years", "12 years", "14 years"),
                            correctIndex = 0,
                            explanation = "Section 82 of the PPC provides absolute immunity (doli incapax) to children under seven years of age."
                        ),
                        Mcq(
                            id = "mcq_crim_ppc_2",
                            question = "Under Section 83 of the PPC, an act of a child above 7 years but under ________ is not an offence if the child has not attained sufficient maturity of understanding.",
                            options = listOf("10 years", "12 years", "14 years", "18 years"),
                            correctIndex = 1,
                            explanation = "Section 83 applies to children between seven and twelve years of age, granting qualified immunity based on mental maturity."
                        ),
                        Mcq(
                            id = "mcq_crim_ppc_3",
                            question = "According to Section 76 of the PPC, a person bound, or by mistake of fact believing himself bound, by law to do an act does not commit an offence. This protection does not apply to a mistake of:",
                            options = listOf("Identify of victim", "Fact", "Law", "Both Fact and Law"),
                            correctIndex = 2,
                            explanation = "Ignorantia juris non excusat: Section 76 and 79 protect mistakes of fact made in good faith, but explicitly exclude mistakes of law."
                        ),
                        Mcq(
                            id = "mcq_crim_ppc_4",
                            question = "Under Section 99 of the Pakistan Penal Code, the right of private defense does not extend to:",
                            options = listOf("Defending ancestral property", "Defending one's sibling", "Inflicting more harm than is necessary to inflict for the purpose of defense", "Unarmed trespassers"),
                            correctIndex = 2,
                            explanation = "Section 99 of the PPC explicitly states that the right of private defense in no case extends to the inflicting of more harm than it is necessary to inflict for the purpose of defense."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_crim_ppc_1",
                            question = "The right of private defence of body extends to causing death if the offense represents which of the following?",
                            year = "LAW-GAT 2022",
                            options = listOf("Simple theft", "Reasonable apprehension of death or grievous hurt", "Trespass", "Defamation"),
                            correctIndex = 1,
                            explanation = "Under Section 100 PPC, private defense of the body extends to causing death if the offense causes reasonable apprehension of death or grievous hurt."
                        ),
                        PastPaperQuestion(
                            id = "pp_crim_ppc_2",
                            question = "Which section of the PPC 1860 deals with the act of a person of unsound mind (insanity defense)?",
                            year = "LAW-GAT 2023",
                            options = listOf("Section 81", "Section 82", "Section 84", "Section 86"),
                            correctIndex = 2,
                            explanation = "Section 84 declares that nothing is an offence which is done by a person who, at the time of doing it, by reason of unsoundness of mind, is incapable of knowing the nature of the act."
                        )
                    )
                ),
                Topic(
                    id = "crim_crpc_fir",
                    subjectId = "crim_law",
                    title = "CrPC: FIR & Police Investigation",
                    overview = "Section 154 of the CrPC establishes the mechanism for lodging a First Information Report (FIR) for cognizable offences. This triggers police investigation (Section 156) and eventual submission of a charge sheet (Challan) under Section 173.",
                    keyConcepts = listOf(
                        "Cognizable vs Non-Cognizable: Police can arrest without warrant in cognizable cases (CrPC 154).",
                        "FIR (Section 154): The formal starting point of criminal procedure.",
                        "Challan / Police Report (Section 173): Submitted within 17 days to a Magistrate detailing findings and listing accused."
                    ),
                    importantSections = listOf(
                        SectionArticle("Section 154", "Information in cognizable cases (FIR)", "Every information relating to the commission of a cognizable offence, if given orally to an officer in charge of a police-station, shall be reduced to writing by him..."),
                        SectionArticle("Section 156", "Investigation into cognizable cases", "Any officer in charge of a police-station may, without the order of a Magistrate, investigate any cognizable case..."),
                        SectionArticle("Section 173", "Report of police officer (Challan)", "Every investigation under this Chapter shall be completed without unnecessary delay, and police must submit a report to magistrate within 17 days.")
                    ),
                    examTips = listOf(
                        "Look for '17 days' in relation to Section 173 report. This is a very standard exam question.",
                        "Understand the role of the Magistrate: after receiving the Section 173 report, the Magistrate can take cognizance under Section 190."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_crim_crpc_1",
                            question = "Under Section 173 of the CrPC, within how many days must a police officer submit an investigation report?",
                            options = listOf("7 days", "14 days", "17 days", "30 days"),
                            correctIndex = 2,
                            explanation = "Section 173 of the CrPC requires the submission of the completed investigation report (challan) to the Magistrate within 17 days."
                        ),
                        Mcq(
                            id = "mcq_crim_crpc_2",
                            question = "Under Section 161 of the CrPC, statements made by witnesses to a investigating police officer during an investigation:",
                            options = listOf("Shall be signed by the person making them", "Shall not be signed by the person making them", "Must be written on stamp paper", "Can only be verbal"),
                            correctIndex = 1,
                            explanation = "Section 162 explicitly declares that no statement made by any person to a police officer in the course of an investigation shall, if reduced to writing, be signed by the person making it."
                        ),
                        Mcq(
                            id = "mcq_crim_crpc_3",
                            question = "Under Section 164 of the CrPC, which judicial authority is empowered to record any confession or statement during investigation?",
                            options = listOf("An Officer in charge of Police Station", "A Magistrate of the First Class", "Any Police Officer not below Superintendent rank", "The District Attorney"),
                            correctIndex = 1,
                            explanation = "Section 164 states that any Magistrate of the First class or any Magistrate of the Second class specially empowered may record confessions/statements made to him in the course of an investigation."
                        ),
                        Mcq(
                            id = "mcq_crim_crpc_4",
                            question = "If an investigation under Chapter XIV cannot be completed within 24 hours of arrest, the police officer must transmit the accused to a Magistrate under which section?",
                            options = listOf("Section 156", "Section 161", "Section 167", "Section 173"),
                            correctIndex = 2,
                            explanation = "Section 167 of the CrPC governs the procedure for remand when investigation cannot be completed within twenty-four hours."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_crim_crpc_1",
                            question = "Section 154 of Code of Criminal Procedure 1898 deals with information recorded on which offences?",
                            year = "LAW-GAT 2023",
                            options = listOf("Non-cognizable offences", "Cognizable offences only", "Bailable offences only", "Civil disputes"),
                            correctIndex = 1,
                            explanation = "Section 154 of CrPC specifically details lodging of First Information Reports (FIRs) in respect of cognizable offences only."
                        ),
                        PastPaperQuestion(
                            id = "pp_crim_crpc_2",
                            question = "Where does any information of non-cognizable cases get entered by police officers under CrPC?",
                            year = "LAW-GAT 2021",
                            options = listOf("First Information Report", "The Station Diary (Roznamcha) under Section 155", "The Case Diary under Section 172", "No entry is recorded"),
                            correctIndex = 1,
                            explanation = "Under Section 155 CrPC, information concerning non-cognizable cases is recorded in the Roznamcha (station diary) and police cannot investigate without a Magistrate's order."
                        )
                    )
                ),
                Topic(
                    id = "crim_crpc_bail",
                    subjectId = "crim_law",
                    title = "CrPC: Bail & Its Classifications",
                    overview = "The law of bail in the CrPC (Chapter XXXIX) balances the liberty of an accused individual and the judicial safety of society. Offences are classified into bailable and non-bailable. The code covers Bailable Bail (Section 496), Non-bailable Bail (Section 497), and Pre-arrest Bail (Section 498).",
                    keyConcepts = listOf(
                        "Section 496: Bail in bailable offences is a matter of absolute right, not a favor.",
                        "Section 497: Bail in non-bailable offences is discretionary and can be granted exception under prohibitions (e.g. if the offence does not carry death/life/10-years sentence, or under special class like women, sick/infirm, or minors).",
                        "Section 498 (Pre-arrest Bail): Protection from arrest to prevent bad-faith humiliation or political victimization."
                    ),
                    importantSections = listOf(
                        SectionArticle("Section 496", "Bail in bailable cases", "When any person other than a person accused of a non-bailable offence is arrested or detained without warrant... he shall be released on bail."),
                        SectionArticle("Section 497", "Bail in non-bailable cases", "When any person accused of any non-bailable offence is arrested... he may be released on bail, but he shall not be so released if there appear reasonable grounds for believing that he has been guilty of an offence punishable with death or imprisonment for life or imprisonment for ten years."),
                        SectionArticle("Section 498", "Power to direct admission to bail", "The High Court or Court of Session may, in any case, whether there be an appeal on conviction or not, direct that any person be admitted to bail.")
                    ),
                    examTips = listOf(
                        "Bail under Section 496 is a fundamental right, while under Section 497 it is completely judicial discretion.",
                        "The main ground for pre-arrest bail under Section 498 is showing ulterior motives, malafide, or animosity from the complainant to cause irreparable damage to the accused's reputation."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_crim_bail_1",
                            question = "Under Section 496 of the Criminal Procedure Code, bail in a bailable offence is considered:",
                            options = listOf("A matter of absolute right", "At the complete discretion of the police", "Only allowed by High Court order", "Prohibited until trial finishes"),
                            correctIndex = 0,
                            explanation = "Section 496 mandates that an accused of a bailable offence is entitled to bail as a matter of right. Subordinate courts cannot deny bail in these cases."
                        ),
                        Mcq(
                            id = "mcq_crim_bail_2",
                            question = "Section 497 of the CrPC restricts granting bail in non-bailable offences carrying which penalty?",
                            options = listOf("Fine only", "Imprisonment of 3 years", "Death, imprisonment for life, or 10 years", "Any sentence"),
                            correctIndex = 2,
                            explanation = "Section 497(1) contains the statutory prohibition where bail is generally refused if there are reasonable grounds that the accused committed an offence punishable with death, life imprisonment, or 10 years."
                        ),
                        Mcq(
                            id = "mcq_crim_bail_3",
                            question = "Which of the following classes is an exception to the prohibition of bail in non-bailable cases under the proviso of Section 497(1) CrPC?",
                            options = listOf("Under-16 minors, women, sick or infirm persons", "Government servants", "First time offenders", "All of the above"),
                            correctIndex = 0,
                            explanation = "The first proviso to Section 497(1) CrPC allows the Court to grant bail even in prohibited cases if the accused is under the age of sixteen years, a woman, or a sick or infirm person."
                        ),
                        Mcq(
                            id = "mcq_crim_bail_4",
                            question = "Can a Magistrate cancel a bail previously granted to an accused in a non-bailable offence under the CrPC?",
                            options = listOf("No, only High Court can cancel", "Yes, under Section 497(5)", "No, bail once given is permanent", "Only on recommendations of Police SSP"),
                            correctIndex = 1,
                            explanation = "Section 497(5) CrPC states that the High Court or Court of Session, and in the case of a person released by itself, any other Court, may cause such person to be arrested and commit him to custody."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_crim_bail_1",
                            question = "Which section of the CrPC deals with the power of High Court and Court of Session to grant pre-arrest bail?",
                            year = "LAW-GAT 2022",
                            options = listOf("Section 496", "Section 497", "Section 498", "Section 499"),
                            correctIndex = 2,
                            explanation = "Pre-arrest bail (bail before arrest) is granted by the High Court or Court of Session under the statutory colors of Section 498 of the Code of Criminal Procedure."
                        ),
                        PastPaperQuestion(
                            id = "pp_crim_bail_2",
                            question = "An essential prerequisite for the grant of pre-arrest bail (Anticipatory Bail) is the existence of:",
                            year = "LAW-GAT 2023",
                            options = listOf("Imminent arrest motivated by malafide or ulterior motives", "Possibility of travel, abroad", "Compromise with the complainant", "Financial deposit of 100,000 PKR"),
                            correctIndex = 0,
                            explanation = "To plead pre-arrest bail under Section 498, the applicant must establish that the intended arrest is with malafide intent, calculated to cause humiliation and disgrace."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "qso_law",
            name = "Qanun-e-Shahadat Order, 1984",
            weight = "20%",
            description = "Detailed principles of QSO 1984, competency of witnesses, oral and documentary proof, burden of truth, and estoppel.",
            iconName = "gavel",
            gradientStart = 0xFF4A154B, // Plum/Grape
            gradientEnd = 0xFF611F69,    // Bright purple
            topics = listOf(
                Topic(
                    id = "qso_competency",
                    subjectId = "qso_law",
                    title = "Competency & Character of Witnesses (Articles 3-17)",
                    overview = "Details who is competent to testify under Islamic and statutory criteria, requirements regarding accomplices, and the count of witnesses required to prove specific contracts.",
                    keyConcepts = listOf(
                        "Article 3: All persons are competent to testify unless the Court considers that they are prevented by tender years, extreme old age, bodily or mental disease.",
                        "Tazkiyah-al-Shuhood: Court determining competency per injunctions of Islam.",
                        "Article 16: Accomplice is a competent witness except in Hudood cases.",
                        "Article 17: Number of witnesses required (generally two men, or one man and two women for financial matters)."
                    ),
                    importantSections = listOf(
                        SectionArticle("Article 3", "Who may testify", "All persons shall be competent to testify unless the Court considers that they are prevented from understanding the questions put to them..."),
                        SectionArticle("Article 16", "Accomplice", "An accomplice shall be a competent witness against an accused person, except in case of an offence punishable with Hadd..."),
                        SectionArticle("Article 17", "Size of Witness Count", "The instrument must be signed by two men or one man and two women to satisfy financial/civil obligations proof.")
                    ),
                    examTips = fontendDesignTips(),
                    mcqs = listOf(
                        Mcq(
                            id = "qso_mcq_comp_1",
                            question = "Who is competent to testify under Article 3 of the Qanun-e-Shahadat Order 1984?",
                            options = listOf("Sane adults only", "Only Muslim male citizens", "All persons, unless prevented by tender years, old age, disease (mental/body)", "Advocates only"),
                            correctIndex = 2,
                            explanation = "Article 3 states that all persons shall be competent to testify unless the Court considers they are prevented from understanding questions due to tender years, extreme age, disease, etc."
                        ),
                        Mcq(
                            id = "qso_mcq_comp_2",
                            question = "Under Article 16 of the QSO 1984, an accomplice is a competent witness against an accused, except in cases punishable with:",
                            options = listOf("Death sentence", "Hadd", "Tazir", "Imprisonment of 14 years"),
                            correctIndex = 1,
                            explanation = "Article 16 explicitly excludes offences punishable with 'Hadd' from the rule that accomplice is a competent witness and can support conviction without corroboration."
                        ),
                        Mcq(
                            id = "qso_mcq_comp_3",
                            question = "According to Article 17 of the QSO, in financial transactions, the instrument of contract should be witnessed by:",
                            options = listOf("Two men, or one man and two women", "One man and one woman", "Two women only", "Any four adult citizens"),
                            correctIndex = 0,
                            explanation = "Article 17(2)(a) states that in matters of financial or future obligations, the instrument shall be attested by two men, or one man and two women."
                        ),
                        Mcq(
                            id = "qso_mcq_comp_4",
                            question = "What is the status of a witness who has been convicted by a court for giving false evidence (perjury) under Article 3 QSO?",
                            options = listOf("He remains fully competent", "He is incompetent to testify unless he has repented and mended his ways", "He is permanently debarred without exception", "He can testify with High Court special permit"),
                            correctIndex = 1,
                            explanation = "Article 3 provides that a person convicted of perjury shall not be competent to testify, unless the court is satisfied that he has repented and mended his ways."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_qso_comp_1",
                            question = "Article 15 of QSO protects a witness from being compelled to answer any question that may incriminate him. However, if he is compelled, such answer can never be used against him in any:",
                            year = "LAW-GAT 2023",
                            options = listOf("Civil suite", "Criminal proceeding (except prosecution for perjury)", "Tax audit", "All of the above"),
                            correctIndex = 1,
                            explanation = "Article 15 provides that no such answer which a witness is compelled to give shall subject him to arrest, or be proved against him in any criminal proceeding, except a prosecution for giving false evidence."
                        ),
                        PastPaperQuestion(
                            id = "pp_qso_comp_2",
                            question = "According to Article 3 of QSO 1984, who determines the competency of a witness per Islamic injunctions of Holy Quran and Sunnah?",
                            year = "LAW-GAT 2022",
                            options = listOf("The Police Investigator", "The Court", "Sectarian Clergymen", "Federal Shariat Court"),
                            correctIndex = 1,
                            explanation = "Article 3 states that the Court shall determine the competence of a witness in accordance with the qualifications prescribed by Quran and Sunnah."
                        )
                    )
                ),
                Topic(
                    id = "qso_relevancy",
                    subjectId = "qso_law",
                    title = "Relevancy of Facts (Articles 18-69)",
                    overview = "Explores of what facts can be proved in a Court of Law. Covers the doctrine of Res Gestae, admissions, confessions made to police, and dying declarations.",
                    keyConcepts = listOf(
                        "Article 19: Facts forming part of the same transaction (Res Gestae).",
                        "Article 37-39: Confessions made under inducement are irrelevant; confessions made to police officers cannot be proved against the accused.",
                        "Article 46(1): Dying Declaration (relevancy of statements of deceased regarding cause of death)."
                    ),
                    importantSections = listOf(
                        SectionArticle("Article 19", "Res Gestae", "Facts which, though not in issue, are so connected with a fact in issue as to form part of the same transaction, are relevant."),
                        SectionArticle("Article 38", "Confession to Police", "No confession made to a police-officer shall be proved as against a person accused of any offence."),
                        SectionArticle("Article 46(1)", "Dying Declaration", "Statement made by a person as to the cause of his death, or as to any of the circumstances of the transaction which resulted in his death.")
                    ),
                    examTips = fontendDesignTips(),
                    mcqs = listOf(
                        Mcq(
                            id = "qso_mcq_rel_1",
                            question = "A confession made by an accused while under custody of a police officer is admissible in evidence under Article 39 if it is made in:",
                            options = listOf("Presence of a Sub-Inspector", "Presence of a Magistrate", "Presence of his defense attorney", "Written form only"),
                            correctIndex = 1,
                            explanation = "Article 39 provides that no confession made by any person whilst in custody of a police officer, unless it be made in the immediate presence of a Magistrate, shall be proved against such person."
                        ),
                        Mcq(
                            id = "qso_mcq_rel_2",
                            question = "Under Article 40 of QSO 1984, when any fact is discovered in consequence of information received from an accused in police custody, how much of that information is admissible?",
                            options = listOf("The entire statement of the accused", "None of it", "So much as relates distinctly to the fact thereby discovered", "Only if confirmed by two independent witnesses"),
                            correctIndex = 2,
                            explanation = "Article 40 (the discovery rule) states that when any fact is discovered in consequence of info from a person accused in police custody, so much of such information, whether confession or not, as relates distinctly to the fact discovered, may be proved."
                        ),
                        Mcq(
                            id = "qso_mcq_rel_3",
                            question = "Which of the following represents an essential rule of a 'Dying Declaration' under Article 46(1) of QSO?",
                            options = listOf("It must be recorded by a Session Judge only", "It can only be written, never verbal", "It is relevant only if the person making it is dead at the time of trial", "It requires the presence of a doctor and two family members"),
                            correctIndex = 2,
                            explanation = "A dying declaration is only admissible/relevant under Article 46(1) if the person who made it has passed away. If the person survives, it cannot be admitted under Article 46(1)."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_qso_rel_1",
                            question = "An admission is defined as any statement, oral or documentary, which suggests an inference to any fact in issue or relevant fact. Admission is defined under which article of QSO?",
                            year = "LAW-GAT 2022",
                            options = listOf("Article 18", "Article 22", "Article 30", "Article 35"),
                            correctIndex = 2,
                            explanation = "Article 30 of the Qanun-e-Shahadat Order 1984 defines an admission."
                        ),
                        PastPaperQuestion(
                            id = "pp_qso_rel_2",
                            question = "Under Article 22 of the QSO, facts which establish the identity of any thing or person whose identity is relevant, are relevant. This article deals with:",
                            year = "LAW-GAT 2023",
                            options = listOf("Admission of guilt", "Dying declaration", "Test Identification Parade (TIP)", "Plea of Alibi"),
                            correctIndex = 2,
                            explanation = "Article 22 governs facts necessary to explain or introduce relevant facts, which includes Test Identification Parades of accused or properties."
                        )
                    )
                ),
                Topic(
                    id = "qso_proof",
                    subjectId = "qso_law",
                    title = "Oral, Documentary Evidence & Burden of Proof (Articles 70-129)",
                    overview = "Details the hierarchy of evidence, primary and secondary documents, the rules of Estoppel, and upon whom the onus of proof rests in civil or criminal litigation.",
                    keyConcepts = listOf(
                        "Article 71: Oral evidence must in all cases be direct.",
                        "Article 72-76: Primary evidence (original document) vs Secondary evidence (notably certified copies, copies made by mechanical processes).",
                        "Article 114: Doctrine of Estoppel (preventing a person from denying a statement they previously made on which another relied).",
                        "Article 117-118: Burden of proof lies on the party asserting a fact."
                    ),
                    importantSections = listOf(
                        SectionArticle("Article 71", "Oral evidence must be direct", "Oral evidence must, in all cases whatever, be direct... if it refers to a fact which could be seen, it must be the evidence of a witness who says he saw it."),
                        SectionArticle("Article 74", "Secondary Evidence", "Defined into certified copies, copies made from original by mechanical process, or oral accounts of contents."),
                        SectionArticle("Article 114", "Estoppel", "When one person has, by his declaration, act or omission, intentionally caused or permitted another... to believe a thing to be true, he shall not be allowed to deny it."),
                        SectionArticle("Article 117", "Burden of proof", "Whoever desires any Court to give judgment as to any legal right or liability dependent on facts which he asserts, must prove that those facts exist.")
                    ),
                    examTips = fontendDesignTips(),
                    mcqs = listOf(
                        Mcq(
                            id = "qso_mcq_prf_1",
                            question = "According to Article 71 of QSO 1984, oral evidence must in all cases be:",
                            options = listOf("Direct", "Corroborated by written records", "Hearsay", "Authenticated by a Oath Commissioner"),
                            correctIndex = 0,
                            explanation = "Article 71 lays down the cardinal rule that oral evidence must, in all cases whatever, be direct."
                        ),
                        Mcq(
                            id = "qso_mcq_prf_2",
                            question = "Which of the following is considered 'Primary Evidence' under Article 73 of the QSO?",
                            options = listOf("Certified copy of a public document", "A photocopy of a photocopy", "The document itself produced for inspection of the Court", "An oral account of the contents of the document"),
                            correctIndex = 2,
                            explanation = "Article 73 defines primary evidence as the document itself produced for the inspection of the Court."
                        ),
                        Mcq(
                            id = "qso_mcq_prf_3",
                            question = "According to Article 121 of the QSO, when a person is accused of any offence, the burden of proving the existence of circumstances bringing the case within general exceptions (such as insanity or self-defense) lies on:",
                            options = listOf("The Prosecution", "The Accused", "The Police Investigator", "Equally shared by prosecution and defense"),
                            correctIndex = 1,
                            explanation = "Article 121 puts the burden of proving general exceptions (Section 76-106 PPC) squarely on the accused."
                        ),
                        Mcq(
                            id = "qso_mcq_prf_4",
                            question = "The rule of 'Estoppel' under Article 114 of QSO applies to:",
                            options = listOf("Criminal trials only", "Civil suits only (and matters of contract/property relations)", "Income tax assessments", "High Court Writ Petitions only"),
                            correctIndex = 1,
                            explanation = "The rule of Estoppel is a rule of civil law/relations and does not apply to criminal trials, where the prosecution must prove guilt beyond reasonable doubt."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_qso_prf_1",
                            question = "Article 114 of the QSO 1984 states that when a person has by his declaration, act or omission, intentionally caused another person to believe a thing to be true, he shall not be allowed to:",
                            year = "LAW-GAT 2021",
                            options = listOf("Challenge the decree", "Deny the truth of that thing in subsequent proceedings", "Hire another lawyer", "Be jailed without warrant"),
                            correctIndex = 1,
                            explanation = "This is the exact codification of the Rule of Estoppel under Article 114, which bars a person from denying the truth of a representation they previously made."
                        ),
                        PastPaperQuestion(
                            id = "pp_qso_prf_2",
                            question = "Under QSO, certified copies of public documents can be presented as:",
                            year = "LAW-GAT 2022",
                            options = listOf("Primary evidence", "Secondary evidence", "Inadmissible paper", "Oral statements of proof"),
                            correctIndex = 1,
                            explanation = "Article 74 and 76 allow certified copies of public documents to be produced as secondary evidence."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "jurisprudence",
            name = "Jurisprudence",
            weight = "10%",
            description = "Study of the philosophy of law, schools of thought, and key analytical concepts.",
            iconName = "book",
            gradientStart = 0xFF2A4365, // Slate/Indigo
            gradientEnd = 0xFF4299E1,    // Light Blue/Cyan
            topics = listOf(
                Topic(
                    id = "juris_analytical",
                    subjectId = "jurisprudence",
                    title = "Analytical Jurisprudence",
                    overview = "Analytical Jurisprudence is a school of thought founded on a scientific analysis of legal systems. John Austin (regarded as the father of English Jurisprudence) defined law as 'the command of the sovereign backed by sanctions'. Jeremy Bentham laid the foundations of utilitarianism which greatly influenced this school.",
                    keyConcepts = listOf(
                        "John Austin's Command Theory: Law contains Command, Sovereign, and Sanction.",
                        "Positivism: Law as it 'is' compared to law as it 'ought to be' (separation of law and morality).",
                        "Jeremy Bentham's Utilitarianism: Law should maximize pleasure and minimize pain (the greatest happiness of the greatest number)."
                    ),
                    importantSections = listOf(
                        SectionArticle("Austin's Formula", "Law = Sovereign + Command + Sanction", "Austin asserted that positive law has three essential elements: it must flow from a determinate sovereign, it must be a command, and there must be a sanction to enforce it."),
                        SectionArticle("Legal Positivism", "Law is self-contained", "Asserts that the validity of law does not depend on moral considerations. Law remains valid even if it is immoral, as long as it has been laid down by a competent authority.")
                    ),
                    examTips = listOf(
                        "Remember Austin's core trio: Sovereign, Command, and Sanction. If any of these are missing, it is not positive law according to Austin.",
                        "Salmond's definition of law is also tested: 'body of principles recognized and applied by the state in the administration of justice'."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_juris_anal_1",
                            question = "Who defined law as 'the command of the sovereign backed by a sanction'?",
                            options = listOf("Salmond", "John Austin", "Holland", "Blackstone"),
                            correctIndex = 1,
                            explanation = "John Austin, the prominent positivist jurist, laid down the Command Theory of Law in his work 'The Province of Jurisprudence Determined'."
                        ),
                        Mcq(
                            id = "mcq_juris_anal_2",
                            question = "According to John Salmond, the primary and essential purpose of a state is the:",
                            options = listOf("Enactment of taxes", "Administration of justice", "Conduct of foreign military operations", "Welfare of its top bureaucrats"),
                            correctIndex = 1,
                            explanation = "John Salmond strongly argued that the main and focal point of a state and its legal apparatus is the administration of justice."
                        ),
                        Mcq(
                            id = "mcq_juris_anal_3",
                            question = "The Pure Theory of Law (the Gründnorm theory) which separates law from sociology and ethics was proposed by:",
                            options = listOf("H.L.A. Hart", "Hans Kelsen", "Roscoe Pound", "Lon Fuller"),
                            correctIndex = 1,
                            explanation = "Hans Kelsen proposed the Pure Theory of Law, asserting that legal systems are made of hierarchies of norms leading up to a basic fundamental norm known as the Gründnorm."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_juris_anal_1",
                            question = "According to Salmond, jurisprudence is the:",
                            year = "LAW-GAT 2022",
                            options = listOf("Science of first principles of the civil law", "Science of nature", "Study of divine decrees", "Interpretation of custom"),
                            correctIndex = 0,
                            explanation = "Salmond defined jurisprudence as the 'science of the first principles of the civil law'."
                        ),
                        PastPaperQuestion(
                            id = "pp_juris_anal_2",
                            question = "In the command theory of Austin, who is considered a Sovereign?",
                            year = "LAW-GAT 2023",
                            options = listOf("A politically superior body who receives habitual obedience and has no habit of obedience to a similar superior", "The Supreme Court Judges", "The Military Dictator", "Any executive authority"),
                            correctIndex = 0,
                            explanation = "Austin's sovereign is characterized by negative and positive marks: he receives habitual obedience from the bulk of society and does not render habitual obedience to any other human superior."
                        )
                    )
                ),
                Topic(
                    id = "juris_sources",
                    subjectId = "jurisprudence",
                    title = "Sources of Law: Legislation, Precedent & Custom",
                    overview = "Legal systems derive their validity and rules from specific sources. Salmond classifies sources into Formal (the state's will) and Material (historical or legal). The three major legal sources are Legislation (statutory laws), Judicial Precedent (judge-made law, doctrine of stare decisis), and Custom (ancient practices holding force of law).",
                    keyConcepts = listOf(
                        "Legislation: Supreme/statutory law created by a direct legislative organ of the state.",
                        "Judicial Precedent (Stare Decisis): Ratio Decidendi (the rational grounds of a judgment, binding) and Obiter Dicta (things said by the way, persuasive only).",
                        "Custom: To have the force of law, custom must be ancient, reasonable, continuously observed, and not oppose statutory law."
                    ),
                    importantSections = listOf(
                        SectionArticle("Ratio Decidendi", "Reason for the decision", "The concrete principle of law formulated by a judge to decide the outcome of a case. This portion of the judgement serves as a binding precedent on lower courts."),
                        SectionArticle("Obiter Dictum", "A saying by the way", "An incidental remark, illustration, or opinion expressed by a judge in a judgement. It is not strictly binding, but has high persuasive merit."),
                        SectionArticle("Stare Decisis", "To stand by things decided", "The legal doctrine that obligates courts to follow historic precedents when making a ruling on subsequent similar issues.")
                    ),
                    examTips = listOf(
                        "Only the 'Ratio Decidendi' forms a binding precedent. 'Obiter Dictum' is strictly persuasive.",
                        "For a custom to be valid as a source of law, it must be 'immemorial' – meaning it has been practiced since time immemorial without interruptions."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_juris_sources_1",
                            question = "What portion of a judicial judgment is considered binding on subordinate courts?",
                            options = listOf("Obiter Dicta", "Ratio Decidendi", "Explanatory footnotes", "The summary of arguments"),
                            correctIndex = 1,
                            explanation = "Ratio Decidendi represents the legal principle and reason for the decision, which alone forms the binding precedent in subsequent similar cases."
                        ),
                        Mcq(
                            id = "mcq_juris_sources_2",
                            question = "According to Salmond, a custom is valid if it is:",
                            options = listOf("Written down in diaries", "Immemorial, reasonable, and peaceably observed", "Established by a government decree", "A practice less than five years old"),
                            correctIndex = 1,
                            explanation = "Valuable legal customs must satisfy tests of antiquity, reasonableness, continuity, and consistency with prevailing statutory law."
                        ),
                        Mcq(
                            id = "mcq_juris_sources_3",
                            question = "Legislation that is composed by a subordinate legislative authority (like a municipal committee) is called:",
                            options = listOf("Supreme Legislation", "Subordinate or Delegated Legislation", "Autonamous Act", "Unconstitutional legislation"),
                            correctIndex = 1,
                            explanation = "Subordinate legislation proceeds from any authority other than the sovereign power, and is dependent for its continued existence on some superior authority."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_juris_sources_1",
                            question = "What does the phrase 'Obiter Dictum' translate to in common legal practice?",
                            year = "LAW-GAT 2021",
                            options = listOf("The rational basis of the ruling", "An incidental legal opinion said by the way", "A final execution decree", "A writ of prohibition"),
                            correctIndex = 1,
                            explanation = "Obiter Dictum translates to 'something said by the way' and represents non-binding persuasion by a judge."
                        ),
                        PastPaperQuestion(
                            id = "pp_juris_sources_2",
                            question = "What is 'Stare Decisis' in judicial practices?",
                            year = "LAW-GAT 2022",
                            options = listOf("To challenge a judge", "To stand by decided matters of precedent", "Recording of oral accounts", "Writ of Certiorari"),
                            correctIndex = 1,
                            explanation = "Stare decisis is a Latin legal doctrine meaning 'to stand by things decided', which establishes judicial binding precedent."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "islamic_juris",
            name = "Islamic Jurisprudence",
            weight = "10%",
            description = "Principles of Shariah, sources of Islamic Law (Usul-al-Fiqh), and traditional schools.",
            iconName = "mosque",
            gradientStart = 0xFF1C3D27, // Forest Green
            gradientEnd = 0xFF2F855A,    // Sage/Emerald Green
            topics = listOf(
                Topic(
                    id = "islamic_sources",
                    subjectId = "islamic_juris",
                    title = "Primary & Secondary Sources",
                    overview = "Islamic Jurisprudence (Usul-al-Fiqh) is built upon a hierarchical list of sources. The primary and absolute sources are the Holy Qur'an and Sunnah (traditions of Prophet Muhammad). Secondary sources are used when no direct solution is found in primary texts, consisting of Ijma (Consensus of Jurists) and Qiyas (Analogical Deduction). Other sources include Istihsan, Istislah, and Urf.",
                    keyConcepts = listOf(
                        "Quran: The supreme, unchangeable source of divine revelation.",
                        "Sunnah: Verifiable sayings, actions, and approvals of the Holy Prophet.",
                        "Ijma (Consensus): Consensus of opinion of the companions or Islamic scholars on a legal issue in a specific era.",
                        "Qiyas (Analogy): Extending an existing ruling (Asl) to a new case (Far') based on a shared effective cause (Illah)."
                    ),
                    importantSections = listOf(
                        SectionArticle("Primary Source 1", "The Holy Qur'an", "The direct word of Allah, supplying foundational laws on marriages, inheritance, crimes, and moral conduct."),
                        SectionArticle("Primary Source 2", "The Sunnah", "Acts, statements, and silent approvals of the Holy Prophet that explain and supplement general Qur'anic injunctions."),
                        SectionArticle("Secondary Source 1", "Ijma (Consensus)", "Considered the third source of law. It provides binding legal rulings once scholars reach a unanimous consensus."),
                        SectionArticle("Secondary Source 2", "Qiyas (Analogy)", "The fourth source. It links a new situation to an ordained situation based on an underlying 'Illah' (common cause).")
                    ),
                    examTips = listOf(
                        "Keep in mind that Ijma requires consensus from legal scholars, not ordinary public.",
                        "Understand the 4 pillars of Qiyas: Asl (original case), Far' (new case), Hukm (original ruling), and Illah (the common cause). Illah is the most frequently tested term!"
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_islamic_src_1",
                            question = "What is the third primary source of Islamic Law?",
                            options = listOf("The Sunnah", "Ijma (Consensus)", "Qiyas (Analogy)", "Ijtihad"),
                            correctIndex = 1,
                            explanation = "The hierarchy of Usul-al-Fiqh goes: 1. Holy Qur'an, 2. Sunnah, 3. Ijma, and 4. Qiyas."
                        ),
                        Mcq(
                            id = "mcq_islamic_src_2",
                            question = "In Qiyas (analogy), the common reason or cause linking the old case to the new case is called:",
                            options = listOf("Asl", "Far'", "Illah", "Hukm"),
                            correctIndex = 2,
                            explanation = "The 'Illah' is the effective or common cause on which the analogical deduction is based (e.g. intoxication for banning wine and other substances)."
                        ),
                        Mcq(
                            id = "mcq_islamic_src_3",
                            question = "The literal meaning of the word 'Sunnah' is:",
                            options = listOf("Consensus", "A trodden path or custom", "Analogical comparison", "Divine revelation"),
                            correctIndex = 1,
                            explanation = "Socio-linguistically, Sunnah means a trodden path, behavior, way of life, or custom. In sharia, it is the practice of Prophet Muhammad."
                        ),
                        Mcq(
                            id = "mcq_islamic_src_4",
                            question = "Ijma that is reached through explicit, spoken and written agreement of all mujtahids is termed as:",
                            options = listOf("Ijma-al-Sukuti (Silent Consensus)", "Ijma-al-Sarih (Explicit Consensus)", "Ijma-al-Sahaba", "Urf"),
                            correctIndex = 1,
                            explanation = "Ijma-al-Sarih is an explicit census where every jurist expresses their agreement openly, whereas Sukuti is a silent consensus where some express agreement and others remain quiet without objection."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_islamic_src_1",
                            question = "Who is the founder of the Hanafi School of Islamic Jurisprudence?",
                            year = "LAW-GAT 2023",
                            options = listOf("Imam Abu Hanifa", "Imam Malik", "Imam Shafi'i", "Imam Ahmad bin Hanbal"),
                            correctIndex = 0,
                            explanation = "Imam Abu Hanifa (80 AH - 150 AH) founded the Hanafi School, which is widely followed in South Asia."
                        ),
                        PastPaperQuestion(
                            id = "pp_islamic_src_2",
                            question = "Which of the following is considered the absolute fundamental primary source of Islamic Shariah?",
                            year = "LAW-GAT 2022",
                            options = listOf("The Sunnah", "The Holy Qur'an", "Ijma", "Qiyas"),
                            correctIndex = 1,
                            explanation = "The Holy Qur'an is the supreme, absolute direct command of Allah and forms the bedrock first primary source of Islamic law."
                        )
                    )
                ),
                Topic(
                    id = "islamic_schools_ijtihad",
                    subjectId = "islamic_juris",
                    title = "Sunni Schools of Thought & Ijtihad",
                    overview = "Islamic Jurisprudence (Fiqh) branched into four classical Sunni schools of thought (Madhhabs) founded by renowned jurists. Each school approaches interpretation (Ijtihad) and secondary principles through distinct analytical methods such as Istihsan (equity) or Maslahah (public interest).",
                    keyConcepts = listOf(
                        "Hanafi School: Founded by Imam Abu Hanifa, known for its extensive reliance on Qiyas and Istihsan (Juristic Preference).",
                        "Maliki School: Founded by Imam Malik, relying heavily on the practice of the people of Medina (Amal ahl al-Medina).",
                        "Shafi'i School: Founded by Imam Al-Shafi'i, who synthesized tradition and reason, formalizing Usul-al-Fiqh in his book 'Al-Risala'.",
                        "Hanbali School: Founded by Imam Ahmad bin Hanbal, known for a literal adherence to Hadith text and minimal use of Qiyas.",
                        "Ijtihad: Independent reasoning of a qualified scholar (Mujtahid) to find a legal ruling where scripture is silent."
                    ),
                    importantSections = listOf(
                        SectionArticle("Istihsan", "Juristic Preference / Equity", "A core mechanism utilized mostly in Hanafi fiqh where a jurist departs from a strict analogical deduction (Qiyas) in favor of a more equitable, convenient alternative to prevent hardship."),
                        SectionArticle("Ijtihad", "Independent Reasoning", "The ultimate intellectual exercise of a Mujtahid scholar to uncover legal solutions. It requires deep command of Arabic, Quranic sciences, and Hadith authentication."),
                        SectionArticle("Al-Risala", "The Epistle", "The pioneering treatise written by Imam Al-Shafi'i, widely considered the first book laying down the structured foundation of Usul-al-Fiqh (Principles of Jurisprudence).")
                    ),
                    examTips = listOf(
                        "Imam Malik's famous collection of Hadith and legal opinions is called 'Al-Muwatta'. This is frequently tested.",
                        "Hanafi school was the official legal code of the Ottoman Empire and Mughal Empire.",
                        "Ijtihad can only be performed by a fully qualified jurist known as a Mujtahid, and is only valid where there is no explicit text (Nass) in the Quran or Sunnah."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_islamic_sch_1",
                            question = "Who authored 'Al-Risala', the famous first treatise on the rules and principles of Islamic Jurisprudence?",
                            options = listOf("Imam Abu Hanifa", "Imam Al-Shafi'i", "Imam Malik", "Imam Al-Ghazali"),
                            correctIndex = 1,
                            explanation = "Imam Al-Shafi'i authored 'Al-Risala', which established Usul-al-Fiqh as an official science."
                        ),
                        Mcq(
                            id = "mcq_islamic_sch_2",
                            question = "The famous Hadith and legal treatise 'Al-Muwatta' was compiled by which of the four Great Jurists?",
                            options = listOf("Imam Ahmad bin Hanbal", "Imam Abu Hanifa", "Imam Malik bin Anas", "Imam Shafi'i"),
                            correctIndex = 2,
                            explanation = "Imam Malik, the founder of the Maliki School, compiled 'Al-Muwatta', which is one of the oldest systematic works of Islamic law."
                        ),
                        Mcq(
                            id = "mcq_islamic_sch_3",
                            question = "Departing from a strict analogy (Qiyas) in favor of a more flexible, convenient, and equitable ruling is a Hanafi school doctrine known as:",
                            options = listOf("Ijtihad", "Istihsan", "Maslahah Mursalah", "Taqlid"),
                            correctIndex = 1,
                            explanation = "Istihsan is juristic preference or equity, which allows departure from strict analogical deduction in order to prevent distress and preserve equity."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_islamic_sch_1",
                            question = "What is the literally translated meaning of the term 'Ijtihad'?",
                            year = "LAW-GAT 2021",
                            options = listOf("Imitation of scholars", "Striving or exerting utmost mental effort", "A consensus of opinions", "Analogical comparison"),
                            correctIndex = 1,
                            explanation = "Ijtihad means exerting oneself or striving to form an independent legal judgment when there is no direct explicit scriptural answer."
                        ),
                        PastPaperQuestion(
                            id = "pp_islamic_sch_2",
                            question = "Which Sunni School of Figh makes significant use of the 'practices of the people of Medina' as a legal source?",
                            year = "LAW-GAT 2022",
                            options = listOf("Hanafi School", "Shafi'i School", "Maliki School", "Hanbali School"),
                            correctIndex = 2,
                            explanation = "The Maliki School, founded by Imam Malik who lived in Medina, considers the practice of the residents of Medina (Amal ahl al-Medina) to be a highly authoritative source."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "contract_torts",
            name = "Contract & Torts",
            weight = "10%",
            description = "Legal essentials of the Contract Act 1872 and the principles of the Law of Torts.",
            iconName = "gavel",
            gradientStart = 0xFF4A5568, // Slate Grey
            gradientEnd = 0xFF718096,    // Warm light grey
            topics = listOf(
                Topic(
                    id = "contract_essentials",
                    subjectId = "contract_torts",
                    title = "Essentials of a Valid Contract (Contract Act 1872)",
                    overview = "Covers the core elements required to make a legal contract under Section 10 of the Contract Act 1872, including proposal, acceptance, consideration, and free consent.",
                    keyConcepts = listOf(
                        "Section 2(h): An agreement enforceable by law is a contract.",
                        "Section 10: Requirements of contracts (free consent, parties competent, lawful consideration, lawful object).",
                        "Coercion, Undue Influence, Fraud, Misrepresentation as causes that vitiate free consent.",
                        "Void Agreement vs Voidable Contract."
                    ),
                    importantSections = listOf(
                        SectionArticle("Section 2(g)", "Void Agreement", "An agreement not enforceable by law is said to be void."),
                        SectionArticle("Section 2(i)", "Voidable Contract", "An agreement enforceable by law at the option of one or more parties, but not at the option of other, is voidable."),
                        SectionArticle("Section 10", "What agreements are contracts", "All agreements are contracts if they are made by the free consent of parties competent to contract, for a lawful consideration..."),
                        SectionArticle("Section 25", "Consideration Rule", "An agreement made without consideration is void, except under specific written/registered domestic relationships.")
                    ),
                    examTips = fontendDesignTips(),
                    mcqs = listOf(
                        Mcq(
                            id = "cont_mcq_1",
                            question = "According to Section 2(h) of the Contract Act 1872, a contract is defined as:",
                            options = listOf("Any written agreement between two parties", "An agreement enforceable by law", "A promise made backed by religious oaths", "An agreement signed before a Magistrate"),
                            correctIndex = 1,
                            explanation = "Section 2(h) defines: 'An agreement enforceable by law is a contract'."
                        ),
                        Mcq(
                            id = "cont_mcq_2",
                            question = "Under Section 15 of the Contract Act, committing or threatening to commit any act forbidden by the Pakistan Penal Code to gain consent is termed as:",
                            options = listOf("Coercion", "Undue Influence", "Fraud", "Misrepresentation"),
                            correctIndex = 0,
                            explanation = "Section 15 defines coercion as committing or threatening to commit any act forbidden by the Penal Code to obtain consent."
                        ),
                        Mcq(
                            id = "cont_mcq_3",
                            question = "Consent is said to be free when it is not caused by Coercion, Undue Influence, Fraud, Misrepresentation, or Mistake. This is defined in which section?",
                            options = listOf("Section 10", "Section 13", "Section 14", "Section 19"),
                            correctIndex = 2,
                            explanation = "Section 14 of the Contract Act 1872 defines Free Consent."
                        ),
                        Mcq(
                            id = "cont_mcq_4",
                            question = "An agreement made by parties who are incompetent to contract (such as a minor child) is:",
                            options = listOf("Voidable at option of minor", "Void ab-initio (void from the very beginning)", "Valid if signed by parents", "Enforceable with special premium"),
                            correctIndex = 1,
                            explanation = "As established in the landmark case of Mohiri Bibee v. Dharmodas Ghose, agreements with minors are void ab-initio under the Contract Act."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "cont_pp_1",
                            question = "According to Section 25, an agreement made without consideration is generally:",
                            year = "LAW-GAT 2023",
                            options = listOf("Voidable", "Void", "Valid and binding", "Suspended"),
                            correctIndex = 1,
                            explanation = "Section 25 states that an agreement made without consideration is void, subject to a few exceptions."
                        )
                    )
                ),
                Topic(
                    id = "torts_behavior",
                    subjectId = "contract_torts",
                    title = "Law of Torts: Negligence, Defamation & Liabilities",
                    overview = "Details civil wrongs (Torts) that result in unliquidated damages. Focuses on the core components of Tortious liability, Negligence, Defamation, Trespass, and Strict Liability.",
                    keyConcepts = listOf(
                        "Injuria sine damno: Legal injury without physical loss (actionable).",
                        "Damnum sine injuria: Financial or physical loss without legal injury (not actionable).",
                        "Negligence: Duty of care, breach of that duty, and resultant damage.",
                        "Strict Liability: Rylands v. Fletcher (hazardous elements escape)."
                    ),
                    importantSections = listOf(
                        SectionArticle("Injuria sine damno", "Maxim of Injury", "Actionable because a legal right of the individual was infringed, even if they suffered no financial collapse."),
                        SectionArticle("Damnum sine injuria", "Maxim of Damage", "Not actionable in torts because no legal right was infringed, such as setting up a competing school that lowers another's profits.")
                    ),
                    examTips = fontendDesignTips(),
                    mcqs = listOf(
                        Mcq(
                            id = "tort_mcq_1",
                            question = "The famous legal maxim 'Injuria sine damno' translates to:",
                            options = listOf("Damage without legal injury", "Legal injury without physical damage or loss", "No remedy without a written deed", "The thing speaks for itself"),
                            correctIndex = 1,
                            explanation = "Injuria sine damno means infringement of a legal private right (injuria) without causing any actual damage or financial loss (damno)."
                        ),
                        Mcq(
                            id = "tort_mcq_2",
                            question = "In the law of Torts, what are the three essential components to prove 'Negligence'?",
                            options = listOf("Written contract, breach of contract, loss", "Existence of duty of care, breach of that duty, consequent damage to plaintiff", "Criminal intent, physical act, fine", "Trespass, force, bodily injury"),
                            correctIndex = 1,
                            explanation = "Negligence requires showing the defendant owed a duty of care, breached that duty, and that breach directly caused damage to the plaintiff."
                        ),
                        Mcq(
                            id = "tort_mcq_3",
                            question = "The famous landmark case 'Rylands v. Fletcher' established which cardinal concept of Tort law?",
                            options = listOf("Private Defamation", "The Doctrine of Strict Liability", "Contributory Negligence", "Assault and Battery"),
                            correctIndex = 1,
                            explanation = "Rylands v. Fletcher (1868) established the rule of Strict Liability, stating that a person who brings and keeps something hazardous on their land is liable if it escapes."
                        ),
                        Mcq(
                            id = "tort_mcq_4",
                            question = "Holding an employer legally liable for the torts committed by their employee during the course of employment is called:",
                            options = listOf("Strict Liability", "Absolute Liability", "Vicarious Liability", "Contributory liability"),
                            correctIndex = 2,
                            explanation = "Vicarious Liability is the doctrine where one person is held liable for another's actions based on their relationship (like master-servant)."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "tort_pp_1",
                            question = "A civil wrong for which the remedy is an action for unliquidated damages, and which is not exclusively the breach of contract or breach of trust is:",
                            year = "LAW-GAT 2022",
                            options = listOf("Crime", "Tort", "Void Contract", "Administrative dispute"),
                            correctIndex = 1,
                            explanation = "This is the classic definition of a Tort as described by Salmond."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "english_gk",
            name = "English & General Knowledge",
            weight = "10%",
            description = "Legal maxims, Latin terminology, English vocabulary, grammar, and general legal history.",
            iconName = "language",
            gradientStart = 0xFF2C3E50, // Steel Slate
            gradientEnd = 0xFF7F8C8D,    // Warm Gray
            topics = listOf(
                Topic(
                    id = "english_maxims",
                    subjectId = "english_gk",
                    title = "Legal Maxims & Latin Terms",
                    overview = "Legal maxims are short, memorable Latin principles widely recognized in judicial drafting and arguments. They provide a concise summary of legal logic and serve as fundamental rules of law across civil and criminal jurisdictions.",
                    keyConcepts = listOf(
                        "Res Ipsa Loquitur: The thing speaks for itself (burden shifts to defendant in obvious negligence cases).",
                        "Audi Alteram Partem: Hear the other side (no man should be condemned unheard - natural justice).",
                        "Actus Non Facit Reum Nisi Mens Sit Rea: An act does not make a person guilty unless there is a guilty mind."
                    ),
                    importantSections = listOf(
                        SectionArticle("Res Ipsa Loquitur", "The thing speaks for itself", "Used in tort law where the mere occurrence of an accident implies negligence, such as a surgeon leaving a scalpel inside a patient."),
                        SectionArticle("Audi Alteram Partem", "No one should be draft-unheard", "A primary component of natural justice and fair trial (Articles 10-A). Courts must offer both sides an equal chance to present evidence."),
                        SectionArticle("Caveat Emptor", "Let the buyer beware", "A commercial law maxim declaring that the buyer is responsible for verifying the quality and suitability of goods before purchasing.")
                    ),
                    examTips = listOf(
                        "Audi Alteram Partem is closely linked to constitutional fair trials. Memorize its precise spelling and translation.",
                        "'Mens rea' refers to state of mind, while 'actus reus' refers to physical conduct. Both are usually required for a crime."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_eg_maxim_1",
                            question = "What does the Latin maxim 'Audi Alteram Partem' mean?",
                            options = listOf("Let the buyer beware", "No one should be condemned unheard", "Against his will", "The thing speaks for itself"),
                            correctIndex = 1,
                            explanation = "Audi Alteram Partem is a fundamental maxim of natural justice translating to 'Hear the other side' or 'No person should be condemned unheard'."
                        ),
                        Mcq(
                            id = "mcq_eg_maxim_2",
                            question = "The maxim 'Res Ipsa Loquitur' is primarily applied in:",
                            options = listOf("Contract law", "Law of Torts (Negligence)", "Family law", "International conventions"),
                            correctIndex = 1,
                            explanation = "Res Ipsa Loquitur translates to 'the thing speaks for itself', which is a rule of evidence in the Law of Torts for negligence cases."
                        ),
                        Mcq(
                            id = "mcq_eg_maxim_3",
                            question = "What does the Latin maxim 'Ubi jus ibi remedium' translate to?",
                            options = listOf("Where there is a right, there is a remedy", "A judge cannot be a witness", "Justice delayed is justice denied", "The law does not care about trifles"),
                            correctIndex = 0,
                            explanation = "'Ubi jus ibi remedium' means that where a legal right exists, there must be a legal remedy to enforce or compensate for its breach."
                        ),
                        Mcq(
                            id = "mcq_eg_maxim_4",
                            question = "The maxim 'Actus non facit reum nisi mens sit rea' asserts that:",
                            options = listOf("Ignorance of law does not excuse", "The act does not make a person guilty unless the mind is also guilty", "An agreement without consideration is void", "A verbal promise is as good as written"),
                            correctIndex = 1,
                            explanation = "This is the core baseline formulation of criminal liability: an act (actus reus) alone is not a crime unless accompanied by criminal intent (mens rea)."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_eg_maxim_1",
                            question = "What does 'Quid Pro Quo' mean in contract transactions?",
                            year = "LAW-GAT 2021",
                            options = listOf("For nothing", "Something for something (Consideration)", "Illegal deal", "A void promise"),
                            correctIndex = 1,
                            explanation = "'Quid Pro Quo' means 'something for something' and represents the element of consideration in contract law."
                        ),
                        PastPaperQuestion(
                            id = "pp_eg_maxim_2",
                            question = "What does 'Vigilantibus et non dormientibus jura subveniunt' mean?",
                            year = "LAW-GAT 2023",
                            options = listOf("The law assists the vigilant, not those who sleep over their rights", "Law is equal for all", "He who comes to equity must come with clean hands", "No court shall try a decided issue"),
                            correctIndex = 0,
                            explanation = "This maxim underlies the Law of Limitation, reminding litigants that courts assist those who are watchful of their civil rights, not those who wait lazily."
                        )
                    )
                ),
                Topic(
                    id = "english_vocab_history",
                    subjectId = "english_gk",
                    title = "Legal Terminology & Vocabulary",
                    overview = "Success in the LAW-GAT depends significantly on understanding technical English vocabulary and formal procedural terminology. This includes professional words used in court filings, judicial decisions, and general vocabulary commonly appearing in legal comprehension passages.",
                    keyConcepts = listOf(
                        "Alibi: A claim or piece of evidence that one was elsewhere when an alleged act, typically a criminal one, took place.",
                        "Amicus Curiae: An impartial adviser, often a voluntary expert or senior advocate, to a court of law in a particular case (literally 'friend of the court').",
                        "De Jure vs De Facto: De jure means existing of right or by lawful authority (legally recognized); de facto means existing in fact or reality, whether with lawful authority or not."
                    ),
                    importantSections = listOf(
                        SectionArticle("Alibi", "Plea of Alibi", "A highly critical defense in criminal cases where the accused proves they were physically present in a completely different location at the precise time of the crime."),
                        SectionArticle("Amicus Curiae", "Friend of the Court", "An independent expert appointed by the bench to assist in complex legal inquiries or constitutional revisions, without representing any subjective litigant party."),
                        SectionArticle("Ad Hoc", "For this specific purpose", "Temporary committee or judge appointed temporarily for a specific mission and dissolved immediately once that goal has been completed.")
                    ),
                    examTips = listOf(
                        "Always distinguish between 'De Jure' (by law) and 'De Facto' (by fact). These are two highly recurrent contrast questions on the exam.",
                        "Remember that an Alibi defense shifts the physical impossibility of commission back to the court, but the burden of proving the alibi under the Qanun-e-Shahadat rests heavily on the accused."
                    ),
                    mcqs = listOf(
                        Mcq(
                            id = "mcq_eg_vocab_1",
                            question = "What does the legal term 'Amicus Curiae' literally translate to?",
                            options = listOf("Under judicial consideration", "Friend of the court", "Without any legal value", "An absolute decree"),
                            correctIndex = 1,
                            explanation = "'Amicus Curiae' is Latin for 'friend of the court' and refers to an independent legal advisor who guides the bench in complex jurisprudence."
                        ),
                        Mcq(
                            id = "mcq_eg_vocab_2",
                            question = "A person who is legally recognized as having full authority has ________ power, as opposed to someone holding only actual practical power.",
                            options = listOf("De Facto", "De Jure", "Prima Facie", "Ipso Facto"),
                            correctIndex = 1,
                            explanation = "'De Jure' means by lawful right or legally recognized status, whereas 'De Facto' means existing in practice or actuality regardless of legal sanction."
                        ),
                        Mcq(
                            id = "mcq_eg_vocab_3",
                            question = "The term 'Ipso Facto' means:",
                            options = listOf("By the fact itself", "By legal right", "For the time being", "A matter under appeal"),
                            correctIndex = 0,
                            explanation = "'Ipso Facto' is Latin and translates directly to 'by the fact itself'."
                        ),
                        Mcq(
                            id = "mcq_eg_vocab_4",
                            question = "What is the meaning of 'Prima Facie'?",
                            options = listOf("At first sight (on the face of it)", "Permanently suspended", "Requires deep investigation", "An ultimate resolution"),
                            correctIndex = 0,
                            explanation = "'Prima Facie' is a Latin expression meaning 'at first sight' or 'based on first impression', indicating a fact seems obvious unless disproved."
                        )
                    ),
                    pastPapers = listOf(
                        PastPaperQuestion(
                            id = "pp_eg_vocab_1",
                            question = "What defense is taken when an accused asserts they were in another city during the commission of a crime?",
                            year = "LAW-GAT 2023",
                            options = listOf("Plea of Insanity", "Plea of Alibi", "Plea of Infancy", "Plea of Duress"),
                            correctIndex = 1,
                            explanation = "A 'Plea of Alibi' is the specific defense asserting physical impossibility of presence at the crime scene because the individual was elsewhere."
                        ),
                        PastPaperQuestion(
                            id = "pp_eg_vocab_2",
                            question = "What is the meaning of the Latin phrase 'Corpus Delicti'?",
                            year = "LAW-GAT 2022",
                            options = listOf("The body of the offense (or physical evidence of a crime)", "Let the buyer beware", "A temporary relief injunction", "Release from custody"),
                            correctIndex = 0,
                            explanation = "'Corpus Delicti' translates to 'the body of crime', meaning the physical substance or evidence establishing that a crime has indeed been committed."
                        )
                    )
                )
            )
        )
    )

    // Helper functions for frontend-design and custom tips
    private fun fontendDesignTips(): List<String> = listOf(
        "Carefully read the exact wording of the statutory articles. In the LAW-GAT, words like 'shall' vs 'may' are extremely crucial.",
        "Solve daily Mock quizzes and track your weakest fields on the stats screen to practice highly repeated diagnostic questions."
    )

    // Helper to get all MCQs combined for quick daily quizzes or mock tests
    val allMcqs: List<Mcq> = subjects.flatMap { s -> s.topics.flatMap { t -> t.mcqs } }
    
    // Past paper questions combined
    val allPastPapers: List<PastPaperQuestion> = subjects.flatMap { s -> s.topics.flatMap { t -> t.pastPapers } }
}
