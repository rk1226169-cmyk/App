package com.example.data.local

object NyayaSeedDataPractice {
    val pyqPapers: List<PyqPaperEntity> = listOf(
        PyqPaperEntity("pyq_djs_24", "DJS Prelims PYQ Set", "Delhi Judicial Service", "2024", "Mixed Law", 15, "Moderate", 8),
        PyqPaperEntity("pyq_up_23", "UP PCS-J Core Law", "UP Judicial Service", "2023", "Criminal", 12, "Moderate", 6),
        PyqPaperEntity("pyq_const_24", "Constitutional Mastery", "Bihar / MP Judiciary", "2024", "Constitutional", 12, "Hard", 6),
        PyqPaperEntity("pyq_civil_23", "Civil & Contract Drill", "Haryana Civil Judge", "2023", "Civil", 10, "Easy", 6)
    )

    val pyqQuestions: List<PyqQuestionEntity> = listOf(
        // DJS Prelims
        PyqQuestionEntity(
            "djs_1", "pyq_djs_24", "Constitutional",
            "Which amendment deleted the Right to Property from the list of Fundamental Rights and moved it to Article 300A?",
            "42nd Amendment Act, 1976", "44th Amendment Act, 1978", "52nd Amendment Act, 1985", "86th Amendment Act, 2002",
            1, "The 44th Constitutional Amendment Act, 1978 omitted Articles 19(1)(f) and 31 and inserted Article 300A making property a legal/constitutional right.", "Art. 300A", 1
        ),
        PyqQuestionEntity(
            "djs_2", "pyq_djs_24", "Criminal",
            "Under the principle laid down in Virsa Singh v. State of Punjab, which element is purely objective?",
            "Intention to cause bodily injury", "Intention to cause death", "Sufficiency of the injury in the ordinary course of nature to cause death", "Knowledge of likelihood of death",
            2, "In Virsa Singh (1958), the Supreme Court held that once intention to inflict the actual bodily injury is proved, whether it is sufficient in the ordinary course of nature to cause death is a purely objective medical inquiry.", "BNS Sec. 101(c) / IPC 300(3)", 2
        ),
        PyqQuestionEntity(
            "djs_3", "pyq_djs_24", "Civil",
            "Constructive Res Judicata is expressly incorporated in which Explanation to Section 11 of the Code of Civil Procedure?",
            "Explanation II", "Explanation III", "Explanation IV", "Explanation VII",
            2, "Explanation IV to Section 11 CPC mandates that any matter which might and ought to have been made ground of defence or attack in a former suit shall be deemed to have been directly and substantially in issue.", "CPC Sec. 11 Expl. IV", 3
        ),
        PyqQuestionEntity(
            "djs_4", "pyq_djs_24", "Procedural",
            "Under BSA Section 63 (formerly Evidence Act Section 65B), when is a certificate NOT required for electronic evidence?",
            "When printout is attested by a notary", "When the original electronic device itself is produced as primary evidence", "When copied to a USB drive in front of police", "When emailed to the Trial Judge",
            1, "Arjun Panditrao Khotkar v. Kailash Kushanrao Gorantyal clarified that a certificate is mandatory only for secondary electronic records, not when the original device is produced directly.", "BSA Sec. 63", 4
        ),
        PyqQuestionEntity(
            "djs_5", "pyq_djs_24", "Commercial",
            "In which case did the Privy Council hold that a minor's agreement is void ab initio?",
            "Carlill v. Carbolic Smoke Ball Co.", "Mohori Bibee v. Dharmodas Ghose", "Satyabrata Ghose v. Mugneeram", "Lalman Shukla v. Gauri Dutt",
            1, "Mohori Bibee v. Dharmodas Ghose (1903) settled that under Section 10 and 11 of the Indian Contract Act, a minor's agreement is completely void ab initio, not merely voidable.", "Contract Act Sec. 11", 5
        ),
        PyqQuestionEntity(
            "djs_6", "pyq_djs_24", "Civil",
            "What is the legal effect of a transfer made during the pendency of a suit under Section 52 of the Transfer of Property Act?",
            "Void ab initio", "Illegal and punishable", "Valid but subservient to the decree of the court", "Automatically cancelled by Registrar",
            2, "Doctrine of Lis Pendens does not invalidate the transfer; it simply binds the transferee to the outcome of the pending litigation.", "TPA Sec. 52", 6
        ),
        PyqQuestionEntity(
            "djs_7", "pyq_djs_24", "Procedural",
            "Mandatory registration of FIR upon disclosure of a cognizable offence was affirmed by a Constitution Bench in:",
            "D.K. Basu v. State of West Bengal", "Lalita Kumari v. Government of UP", "Arnesh Kumar v. State of Bihar", "Sakiri Vasu v. State of UP",
            1, "Lalita Kumari (2013) held that registration of FIR is mandatory under Section 154 CrPC (now Sec. 173 BNSS) if the information discloses commission of a cognizable offence.", "BNSS Sec. 173", 7
        ),
        PyqQuestionEntity(
            "djs_8", "pyq_djs_24", "Constitutional",
            "Which writ is issued to restrain a person from holding a public office to which he is not entitled?",
            "Mandamus", "Certiorari", "Quo Warranto", "Prohibition",
            2, "Quo Warranto ('by what authority') inquires into the legality of a claim to a public office. Any public-spirited person can apply (locus standi relaxed).", "Art. 32 / 226", 8
        ),

        // UP PCS-J Criminal
        PyqQuestionEntity(
            "up_1", "pyq_up_23", "Criminal",
            "Minimum number of persons required to constitute an 'unlawful assembly' is:",
            "Two", "Three", "Five", "Seven",
            2, "An assembly of five or more persons with a specified unlawful common object constitutes an unlawful assembly.", "BNS Sec. 189", 1
        ),
        PyqQuestionEntity(
            "up_2", "pyq_up_23", "Criminal",
            "In Criminal Breach of Trust, how does the offender initially obtain possession of the property?",
            "By trespass", "By deception from the inception", "By lawful entrustment or dominion", "By extortion",
            2, "Lawful entrustment followed by dishonest misappropriation distinguishes CBT from Cheating (where deception exists at inception).", "BNS Sec. 316", 2
        ),
        PyqQuestionEntity(
            "up_3", "pyq_up_23", "Procedural",
            "Under Indian law, a dying declaration is admissible:",
            "Only if declarant was under imminent expectation of death", "Even if declarant had no expectation of death at the time", "Only if recorded by a Judicial Magistrate", "Only in murder trials",
            1, "Unlike English law, BSA Sec. 26(a) (Sec. 32(1) Evidence Act) does NOT require expectation of death, and applies in both civil and criminal proceedings.", "BSA Sec. 26(a)", 3
        ),
        PyqQuestionEntity(
            "up_4", "pyq_up_23", "Procedural",
            "Maximum period for filing a chargesheet before default bail accrues in an offence punishable with life imprisonment is:",
            "30 days", "60 days", "90 days", "120 days",
            2, "Under BNSS Sec. 187(3), 90 days applies to offences punishable with death, life imprisonment, or 10 years or more; 60 days applies to all other offences.", "BNSS Sec. 187", 4
        ),
        PyqQuestionEntity(
            "up_5", "pyq_up_23", "Criminal",
            "In Pyare Lal Bhargava v. State of Rajasthan, taking government files home temporarily to alter them amounted to:",
            "Criminal trespass only", "Theft", "Cheating", "No offence",
            1, "Temporarily moving property out of possession with dishonest intention (causing wrongful loss or gain) completes the offence of theft.", "BNS Sec. 303", 5
        ),
        PyqQuestionEntity(
            "up_6", "pyq_up_23", "Procedural",
            "Which classic English case established the doctrine of Res Gestae through a distressed phone call?",
            "Ratten v. The Queen", "Taylor v. Caldwell", "Hadley v. Baxendale", "Donoghue v. Stevenson",
            0, "In Ratten v. The Queen (1971), the victim's frantic call 'Get me the police please!' moments before her death was admitted as part of the same transaction.", "BSA Sec. 4", 6
        ),

        // Constitutional
        PyqQuestionEntity(
            "co_1", "pyq_const_24", "Constitutional",
            "The 'Golden Triangle' of the Indian Constitution consists of:",
            "Articles 12, 13 and 32", "Articles 14, 19 and 21", "Articles 15, 16 and 17", "Articles 20, 21 and 22",
            1, "In Maneka Gandhi (1978), the Supreme Court held that Articles 14, 19, and 21 are not mutually exclusive but form a Golden Triangle testing every law affecting personal liberty.", "Art. 14, 19, 21", 1
        ),
        PyqQuestionEntity(
            "co_2", "pyq_const_24", "Constitutional",
            "The nine-judge bench judgment affirming Right to Privacy as intrinsic to Article 21 is:",
            "K.S. Puttaswamy v. Union of India", "Shreya Singhal v. Union of India", "Navtej Singh Johar v. Union of India", "ADM Jabalpur v. Shivkant Shukla",
            0, "In Justice K.S. Puttaswamy (Retd.) v. Union of India (2017), nine judges unanimously overruled M.P. Sharma and Kharak Singh.", "Art. 21", 2
        ),
        PyqQuestionEntity(
            "co_3", "pyq_const_24", "Constitutional",
            "Which doctrine preserves constitutional amendments while striking down only those impairing essential identity?",
            "Doctrine of Eclipse", "Doctrine of Basic Structure", "Doctrine of Pith and Substance", "Doctrine of Colourable Legislation",
            1, "Evolved in Kesavananda Bharati (1973) by a 7:6 majority, Parliament's amending power under Art. 368 cannot alter the Basic Structure.", "Art. 368", 3
        ),
        PyqQuestionEntity(
            "co_4", "pyq_const_24", "Constitutional",
            "Which two Fundamental Rights cannot be suspended even during a Proclamation of Emergency under Article 359?",
            "Articles 14 and 19", "Articles 19 and 21", "Articles 20 and 21", "Articles 21 and 32",
            2, "The 44th Constitutional Amendment Act, 1978 expressly shielded Articles 20 and 21 from suspension during Emergencies.", "Art. 359", 4
        ),
        PyqQuestionEntity(
            "co_5", "pyq_const_24", "Constitutional",
            "Which Supreme Court ruling struck down Section 66A of the IT Act for violating Article 19(1)(a)?",
            "Anuradha Bhasin v. Union of India", "Shreya Singhal v. Union of India", "Romesh Thappar v. State of Madras", "Bennett Coleman v. Union of India",
            1, "Shreya Singhal (2015) struck down Section 66A IT Act as vague, overbroad, and having a chilling effect on free speech.", "Art. 19(1)(a)", 5
        ),
        PyqQuestionEntity(
            "co_6", "pyq_const_24", "Constitutional",
            "Article 32 was famously described as the 'heart and soul of the Constitution' by:",
            "Mahatma Gandhi", "Dr. Rajendra Prasad", "Dr. B.R. Ambedkar", "Pandit Jawaharlal Nehru",
            2, "Dr. B.R. Ambedkar emphasized during Constituent Assembly debates that without Art. 32 the Constitution would be a nullity.", "Art. 32", 6
        ),

        // Civil & Contract
        PyqQuestionEntity(
            "ci_1", "pyq_civil_23", "Civil",
            "Section 10 of CPC (Res Sub Judice) bars:",
            "Institution of the subsequent suit", "Trial of the subsequent suit", "Grant of temporary injunction", "Filing of written statement",
            1, "Res Sub Judice stays only the trial of the subsequently instituted suit; interlocutory orders may still be passed.", "CPC Sec. 10", 1
        ),
        PyqQuestionEntity(
            "ci_2", "pyq_civil_23", "Commercial",
            "Section 56 of the Indian Contract Act embodies which doctrine?",
            "Privity of Contract", "Supervening Impossibility (Frustration)", "Estoppel", "Caveat Emptor",
            1, "Section 56 renders agreements to do impossible acts void initially or upon supervening impossibility.", "Contract Act Sec. 56", 2
        ),
        PyqQuestionEntity(
            "ci_3", "pyq_civil_23", "Civil",
            "By the 2018 Amendment to the Specific Relief Act, specific performance became:",
            "Strictly discretionary", "A general statutory rule subject to limited exceptions", "Abolished for commercial contracts", "Available only in High Courts",
            1, "Section 10 was substituted with 'shall be enforced by the court' subject to Sections 11(2), 14, and 16.", "SRA Sec. 10", 3
        ),
        PyqQuestionEntity(
            "ci_4", "pyq_civil_23", "Commercial",
            "The landmark Indian case establishing that commercial difficulty does not amount to frustration is:",
            "Satyabrata Ghose v. Mugneeram", "Balfour v. Balfour", "Currie v. Misa", "Krell v. Henry",
            0, "In Satyabrata Ghose (1954), Justice Mukherjea distinguished English frustration from Indian Section 56 and held mere delay/hardship does not trigger discharge.", "Contract Act Sec. 56", 4
        ),
        PyqQuestionEntity(
            "ci_5", "pyq_civil_23", "Commercial",
            "Which domestic agreement failed to create legal obligations in Balfour v. Balfour?",
            "Partnership deed between brothers", "Husband's promise of monthly allowance to wife living abroad", "Property partition among cousins", "Sale of car between friends",
            1, "Balfour v. Balfour (1919) held that ordinary domestic arrangements lack intention to create legal relations.", "Contract Act Sec. 10", 5
        ),
        PyqQuestionEntity(
            "ci_6", "pyq_civil_23", "Civil",
            "Under Section 20 of the Specific Relief Act (as amended), notice period required before substituted performance is:",
            "7 days", "15 days", "30 days", "60 days",
            2, "Section 20(2) mandates at least 30 days' written notice to the party in breach before getting the contract performed by a third party.", "SRA Sec. 20", 6
        )
    )

    val currentAffairs: List<CurrentAffairEntity> = listOf(
        CurrentAffairEntity(
            "ca_1",
            "Full Implementation Milestones of BNS, BNSS & BSA Criminal Codes",
            "Dec 2026", "Legislation",
            "High Courts across India have issued standardized practice directions aligning pending investigation diaries, electronic evidence hash-value certificates (Sec. 63 BSA), and Zero FIR workflows across district trial courts.",
            "Exam Focus: Remember transitional saving clause — trials instituted before July 1, 2024 continue under CrPC, while fresh FIRs attract BNSS.",
            "BNS Sec. 103, 303 • BNSS Sec. 173, 187 • BSA Sec. 63", 4, 1
        ),
        CurrentAffairEntity(
            "ca_2",
            "Supreme Court Reaffirms Proportionality & Judicial Review in Administrative Action",
            "Dec 2026", "Supreme Court",
            "A Constitutional Bench underscored that state restrictions affecting livelihood and digital access must strictly satisfy the four-pronged proportionality test derived from Puttaswamy and Modern Dental College.",
            "Exam Focus: Distinguish Wednesbury unreasonableness from the sharper proportionality test in Mains Essay answers.",
            "Constitution Art. 14, 19(1)(a), 19(1)(g), 21", 5, 2
        ),
        CurrentAffairEntity(
            "ca_3",
            "All-India Judicial Services & High Court Pendency Reduction Initiatives",
            "Nov 2026", "Appointments",
            "Judicial academies expanded digital court-management modules, hybrid hearings, and e-Courts Phase III paperless case dossiers to fast-track civil execution proceedings and commercial disputes.",
            "Exam Focus: Helpful for Judiciary Interview & Mains GS answers on Article 21 (Right to Speedy Trial).",
            "Art. 21 • Art. 233-235 Subordinate Judiciary", 3, 3
        ),
        CurrentAffairEntity(
            "ca_4",
            "Digital Personal Data Protection Rules & Privacy Jurisprudence",
            "Nov 2026", "Legislation",
            "Regulatory frameworks emphasizing verifiable consent, data fiduciary obligations, and purpose limitation continue to intersect with Article 21 informational privacy protections.",
            "Exam Focus: Link Puttaswamy (2017) with statutory exemptions for judicial functions and legal claims.",
            "Art. 21 • Puttaswamy (2017) • BSA Electronic Records", 4, 4
        ),
        CurrentAffairEntity(
            "ca_5",
            "Arbitration Reforms & Limited Court Interference under Section 34",
            "Oct 2026", "Supreme Court",
            "Reiterating minimal judicial intervention, the apex court reminded commercial courts not to re-appreciate evidence while reviewing arbitral awards on patent illegality grounds.",
            "Exam Focus: Vital for Delhi, Maharashtra & Commercial Court judiciary aspirants.",
            "Arbitration Act Sec. 11, 34, 37 • Contract Act Sec. 73", 4, 5
        )
    )

    val lectures: List<LectureEntity> = listOf(
        LectureEntity(
            "lec_1",
            "Golden Triangle of the Constitution: Art. 14, 19 & 21",
            "Justice R. Menon (Retd.)", "Constitutional", "18 min", "Core Foundation",
            "Trace the landmark doctrinal leap from A.K. Gopalan's siloed reading to Maneka Gandhi's substantive due process and modern privacy jurisprudence.",
            "00:00|A.K. Gopalan & Siloed Rights;;05:15|Maneka Gandhi Turning Point;;11:30|Proportionality & Puttaswamy;;15:40|Mains Answer Framework",
            "Welcome to Nyaya Prep masterclass on the Golden Triangle of the Indian Constitution. In A.K. Gopalan versus State of Madras, nineteen fifty, the Supreme Court viewed Fundamental Rights as watertight compartments. Article twenty-one merely checked whether a law existed. Everything transformed in nineteen seventy-eight in Maneka Gandhi versus Union of India. The Court ruled that Articles fourteen, nineteen, and twenty-one are interconnected threads. Any procedure depriving life or personal liberty must be fair, just, and reasonable — not arbitrary, fanciful, or oppressive. Decades later, Justice K.S. Puttaswamy cemented privacy inside Article twenty-one and introduced the four-step proportionality test: legality, legitimate goal, rational suitability, and least restrictive means. For Judiciary Mains, always anchor your constitutional answers with this evolutionary triangle.",
            1
        ),
        LectureEntity(
            "lec_2",
            "Culpable Homicide vs. Murder: Mastering the Virsa Singh Test",
            "Prof. Ananya Deshmukh", "Criminal", "22 min", "Mains Special",
            "Dissect the fine boundary between culpable homicide not amounting to murder and murder using BNS Sections 100-101 and classic Supreme Court rulings.",
            "00:00|Anatomy of Section 100 & 101;;06:20|R. v. Govinda Probability Scale;;12:40|Four Steps of Virsa Singh;;18:10|Solving Problem Questions",
            "Understanding the distinction between culpable homicide and murder is the single most tested topic in Indian Judiciary exams. Start with Justice Melvill's classic ruling in R versus Govinda: the difference hinges on the degree of probability of death. Intention to cause bodily injury likely to cause death falls under culpable homicide. When that injury is sufficient in the ordinary course of nature to cause death, it elevates to murder under Section one hundred and one, clause thirdly, formerly IPC Section three hundred thirdly. Under the Virsa Singh test, the prosecution proves four elements: first, a bodily injury exists; second, the nature of the injury; third, an intention to inflict that particular injury — not accidental; and fourth, objectively speaking, the injury was sufficient in the ordinary course of nature to cause death. Always apply this four-part checklist before exploring the five exceptions.",
            2
        ),
        LectureEntity(
            "lec_3",
            "Res Judicata & Constructive Res Judicata in CPC",
            "Adv. Vikramaditya Rao", "Civil", "16 min", "Prelims + Mains",
            "Master all five essential conditions of Section 11 CPC, Explanations I to VIII, and how to separate Res Sub Judice from Res Judicata.",
            "00:00|Three Roman Maxims;;04:30|Section 10 vs Section 11;;09:00|Explanation IV Trap;;13:15|Writ Petitions & Execution",
            "Section eleven of the Code of Civil Procedure enforces finality in litigation through the doctrine of Res Judicata. Remember the three foundational maxims: no person should be vexed twice for the same cause; the State has an interest in ending litigation; and a judicial decision must be accepted as correct. Unlike Section ten, which stays only the trial of a pending suit, Section eleven completely bars trying a suit or issue already heard and finally decided between the same parties litigating under the same title by a competent court. Pay special attention to Explanation four on Constructive Res Judicata: matters that might and ought to have been raised in the prior suit are barred forever. Also remember Explanation seven extends Res Judicata to execution proceedings.",
            3
        ),
        LectureEntity(
            "lec_4",
            "Electronic Evidence & Dying Declarations under BSA",
            "Dr. Kavita Sharma", "Procedural", "19 min", "Updated Code",
            "Practical breakdown of Section 63 certificates, Arjun Panditrao guidelines, and evaluating uncorroborated dying declarations.",
            "00:00|BSA Structural Highlights;;05:00|Primary vs Secondary Digital Proof;;10:40|Sec. 63 Certificate Essentials;;15:00|Dying Declaration Reliability",
            "Under the Bharatiya Sakshya Adhiniyam, electronic and digital records enjoy parity with documentary evidence, governed by Section sixty-three — replacing Section sixty-five B of the Evidence Act. Following Arjun Panditrao Khotkar, remember one golden rule: if the original device itself is produced in court, it is primary evidence and needs no certificate. For copies, printouts, or extracted media, a Section sixty-three certificate containing hash values and device details is mandatory. Turning to dying declarations under Section twenty-six, Indian law does not require expectation of death. As laid down in Khushal Rao and Laxman versus State of Maharashtra, a truthful, voluntary dying declaration can be the sole basis of conviction without corroboration, even without a formal doctor's fitness certificate if the Magistrate is satisfied of mental competence.",
            4
        )
    )
}
