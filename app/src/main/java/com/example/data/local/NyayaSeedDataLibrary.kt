package com.example.data.local

object NyayaSeedDataLibrary {
    val bareActs: List<BareActEntity> = listOf(
        BareActEntity(
            id = "const",
            shortTitle = "Constitution",
            fullTitle = "Constitution of India, 1950",
            category = "Constitutional",
            year = "1950",
            oldEquivalent = "Supreme Law of the Land",
            description = "Fundamental rights, directive principles, judiciary powers, writs, federalism, and constitutional amendment doctrine.",
            totalSectionsLabel = "395 Articles • 12 Schedules",
            accentHex = 0xFF14233C
        ),
        BareActEntity(
            id = "bns",
            shortTitle = "BNS / IPC",
            fullTitle = "Bharatiya Nyaya Sanhita, 2023",
            category = "Criminal",
            year = "2023",
            oldEquivalent = "Replaces IPC, 1860",
            description = "Substantive criminal law covering offences against human body, property, public tranquility, and general exceptions.",
            totalSectionsLabel = "358 Sections • 20 Chapters",
            accentHex = 0xFF7B2432
        ),
        BareActEntity(
            id = "bnss",
            shortTitle = "BNSS / CrPC",
            fullTitle = "Bharatiya Nagarik Suraksha Sanhita, 2023",
            category = "Procedural",
            year = "2023",
            oldEquivalent = "Replaces CrPC, 1973",
            description = "Criminal procedure governing arrest, FIR, investigation, bail, cognizance, charge framing, trial, and appeals.",
            totalSectionsLabel = "531 Sections • 39 Chapters",
            accentHex = 0xFF1E563E
        ),
        BareActEntity(
            id = "bsa",
            shortTitle = "BSA / Evidence",
            fullTitle = "Bharatiya Sakshya Adhiniyam, 2023",
            category = "Procedural",
            year = "2023",
            oldEquivalent = "Replaces Evidence Act, 1872",
            description = "Rules of relevancy, admissions, confessions, dying declarations, electronic evidence, burden of proof, and estoppel.",
            totalSectionsLabel = "170 Sections • 12 Chapters",
            accentHex = 0xFF6B4C1A
        ),
        BareActEntity(
            id = "cpc",
            shortTitle = "CPC, 1908",
            fullTitle = "Code of Civil Procedure, 1908",
            category = "Civil",
            year = "1908",
            oldEquivalent = "Civil Suits & Execution",
            description = "Jurisdiction, res sub judice, res judicata, pleadings, injunctions, decrees, execution, appeals, and revision.",
            totalSectionsLabel = "158 Sections • 51 Orders",
            accentHex = 0xFF283E63
        ),
        BareActEntity(
            id = "ica",
            shortTitle = "Contract Act",
            fullTitle = "Indian Contract Act, 1872",
            category = "Commercial",
            year = "1872",
            oldEquivalent = "Core Substantive Civil Law",
            description = "Formation of contract, free consent, void agreements, frustration, remedies for breach, indemnity, guarantee, and agency.",
            totalSectionsLabel = "238 Sections • 11 Chapters",
            accentHex = 0xFF4A355F
        ),
        BareActEntity(
            id = "tpa",
            shortTitle = "Transfer of Property",
            fullTitle = "Transfer of Property Act, 1882",
            category = "Civil",
            year = "1882",
            oldEquivalent = "Immovable Property Law",
            description = "Lis pendens, part performance, ostensible owner, mortgage, lease, gift, sale, and actionable claims.",
            totalSectionsLabel = "137 Sections • 8 Chapters",
            accentHex = 0xFF2C5B63
        ),
        BareActEntity(
            id = "sra",
            shortTitle = "Specific Relief",
            fullTitle = "Specific Relief Act, 1963",
            category = "Civil",
            year = "1963",
            oldEquivalent = "Amended in 2018",
            description = "Recovery of possession, specific performance, substituted performance, rectification, cancellation, and injunctions.",
            totalSectionsLabel = "44 Sections • 8 Chapters",
            accentHex = 0xFF5C4033
        )
    )

    val sections: List<ActSectionEntity> = listOf(
        // Constitution
        ActSectionEntity(
            id = "const_14", actId = "const", numberLabel = "Article 14",
            title = "Equality before law",
            bareText = "The State shall not deny to any person equality before the law or the equal protection of the laws within the territory of India.",
            explanation = "Combines the negative English concept of 'equality before law' (Dicey's Rule of Law) with the positive American concept of 'equal protection of laws'. Permits reasonable classification based on intelligible differentia with rational nexus, and prohibits arbitrariness.",
            landmarkCases = "E.P. Royappa v. State of Tamil Nadu (1974); Maneka Gandhi v. Union of India (1978); Shayara Bano v. Union of India (2017)",
            examTip = "Available to both citizens and non-citizens. Classic Prelims trap: Art. 14 permits reasonable classification, NOT class legislation.",
            sortOrder = 1
        ),
        ActSectionEntity(
            id = "const_19", actId = "const", numberLabel = "Article 19",
            title = "Protection of certain rights regarding freedom of speech, etc.",
            bareText = "All citizens shall have the right (a) to freedom of speech and expression; (b) to assemble peaceably and without arms; (c) to form associations or unions or co-operative societies; (d) to move freely throughout the territory of India; (e) to reside and settle in any part of India; (g) to practise any profession, or carry on any trade or business.",
            explanation = "Protected exclusively for Indian citizens. Subject to reasonable restrictions under clauses (2) to (6). Right to property under 19(1)(f) was omitted by the 44th Amendment Act, 1978.",
            landmarkCases = "Romesh Thappar v. State of Madras (1950); Shreya Singhal v. Union of India (2015); Anuradha Bhasin v. Union of India (2020)",
            examTip = "Golden Triangle links Articles 14, 19, and 21. Remember 8 reasonable restrictions under Art. 19(2)!",
            sortOrder = 2
        ),
        ActSectionEntity(
            id = "const_21", actId = "const", numberLabel = "Article 21",
            title = "Protection of life and personal liberty",
            bareText = "No person shall be deprived of his life or personal liberty except according to procedure established by law.",
            explanation = "Transformed by Maneka Gandhi from mere 'procedure established by law' to 'fair, just, and reasonable' procedure akin to substantive due process. Encompasses dignity, privacy, livelihood, clean environment, speedy trial, and legal aid.",
            landmarkCases = "A.K. Gopalan v. State of Madras (1950); Maneka Gandhi v. Union of India (1978); K.S. Puttaswamy v. Union of India (2017)",
            examTip = "Cannot be suspended even during a National Emergency (44th Amendment Act, 1978).",
            sortOrder = 3
        ),
        ActSectionEntity(
            id = "const_32", actId = "const", numberLabel = "Article 32",
            title = "Remedies for enforcement of Fundamental Rights",
            bareText = "The right to move the Supreme Court by appropriate proceedings for the enforcement of the rights conferred by Part III is guaranteed. The Supreme Court shall have power to issue writs including habeas corpus, mandamus, prohibition, quo warranto and certiorari.",
            explanation = "Dr. B.R. Ambedkar termed Article 32 the 'heart and soul of the Constitution'. Part of the Basic Structure. Unlike Art. 226, it enforces ONLY Fundamental Rights.",
            landmarkCases = "L. Chandra Kumar v. Union of India (1997); Bandhua Mukti Morcha v. Union of India (1984)",
            examTip = "Art. 32 itself is a Fundamental Right; Art. 226 is a Constitutional Right with wider writ jurisdiction.",
            sortOrder = 4
        ),
        ActSectionEntity(
            id = "const_368", actId = "const", numberLabel = "Article 368",
            title = "Power of Parliament to amend the Constitution",
            bareText = "Parliament may in exercise of its constituent power amend by way of addition, variation or repeal any provision of this Constitution in accordance with the procedure laid down in this article.",
            explanation = "Three modes exist in India (simple majority outside Art. 368, special majority, and special majority + half of State legislatures). Limited by the Basic Structure Doctrine.",
            landmarkCases = "Kesavananda Bharati v. State of Kerala (1973); Minerva Mills v. Union of India (1980)",
            examTip = "24th Amendment made Presidential assent to Constitutional Amendment Bills mandatory.",
            sortOrder = 5
        ),
        // BNS / IPC
        ActSectionEntity(
            id = "bns_100", actId = "bns", numberLabel = "Section 100 / 101",
            title = "Culpable Homicide and Murder",
            bareText = "Whoever causes death by doing an act with the intention of causing death, or with the intention of causing such bodily injury as is likely to cause death, or with the knowledge that he is likely by such act to cause death, commits the offence of culpable homicide. Subject to 5 exceptions, culpable homicide is murder under Section 101 (formerly IPC Section 300).",
            explanation = "Every murder is culpable homicide, but not every culpable homicide is murder. Justice Melvill's classic distinction in R. v. Govinda hinges on degree of probability of death.",
            landmarkCases = "R. v. Govinda (1876); Virsa Singh v. State of Punjab (1958); K.M. Nanavati v. State of Maharashtra (1962)",
            examTip = "Memorize the 4 requirements of the Virsa Singh test for clause thirdly (IPC 300 / BNS 101(c)).",
            sortOrder = 1
        ),
        ActSectionEntity(
            id = "bns_190", actId = "bns", numberLabel = "Section 190",
            title = "Constructive Liability in Unlawful Assembly",
            bareText = "If an offence is committed by any member of an unlawful assembly in prosecution of the common object of that assembly, every person who at the time of committing that offence is a member of the same assembly is guilty of that offence.",
            explanation = "Corresponds to IPC Section 149. Creates a distinct substantive offence based on common object (minimum 5 persons), unlike common intention (Sec. 3(5) BNS / Sec. 34 IPC) which is a rule of evidence requiring prior meeting of minds.",
            landmarkCases = "Kripal Singh v. State of UP; Mizaji v. State of UP (1959)",
            examTip = "Frequent Mains question: Contrast Common Intention vs. Common Object with landmark cases.",
            sortOrder = 2
        ),
        ActSectionEntity(
            id = "bns_303", actId = "bns", numberLabel = "Section 303",
            title = "Theft",
            bareText = "Whoever, intending to take dishonestly any movable property out of the possession of any person without that person's consent, moves that property in order to such taking, is said to commit theft.",
            explanation = "Replaces IPC Section 378. Five essential ingredients: dishonest intention, movable property, possession of another, absence of consent, and moving of property. Even severance from earth converts immovable into movable.",
            landmarkCases = "Pyare Lal Bhargava v. State of Rajasthan (1963); K.N. Mehra v. State of Rajasthan (1957)",
            examTip = "Temporary dishonest deprivation satisfies 'dishonest intention'.",
            sortOrder = 3
        ),
        ActSectionEntity(
            id = "bns_316", actId = "bns", numberLabel = "Section 316 & 318",
            title = "Criminal Breach of Trust & Cheating",
            bareText = "Whoever, being in any manner entrusted with property, dishonestly misappropriates or converts to his own use that property commits criminal breach of trust (Sec. 316). Cheating (Sec. 318) involves deceiving any person fraudulently or dishonestly inducing delivery of property.",
            explanation = "Key distinction: In CBT, initial possession is lawful via entrustment. In Cheating, deception exists from the very inception.",
            landmarkCases = "Hridaya Ranjan Prasad Verma v. State of Bihar (2000); Velji Raghavji Patel v. State of Maharashtra (1965)",
            examTip = "Always check 'inception of mens rea' to solve factual Mains problem questions.",
            sortOrder = 4
        ),
        // BNSS / CrPC
        ActSectionEntity(
            id = "bnss_35", actId = "bnss", numberLabel = "Section 35",
            title = "When police may arrest without warrant",
            bareText = "Any police officer may without an order from a Magistrate and without a warrant arrest any person who commits a cognizable offence in his presence, or against whom reasonable suspicion exists. For offences punishable up to 7 years, reasons must be recorded in writing and notice of appearance issued where arrest is not necessary.",
            explanation = "Replaces CrPC Section 41 & 41A. Incorporates Arnesh Kumar guidelines preventing automatic arrests and requiring mandatory notice of appearance.",
            landmarkCases = "D.K. Basu v. State of West Bengal (1997); Arnesh Kumar v. State of Bihar (2014); Satender Kumar Antil v. CBI (2022)",
            examTip = "Under BNSS Sec. 35(7), prior DSP permission is needed for arrest of infirm/60+ persons for offences under 3 years.",
            sortOrder = 1
        ),
        ActSectionEntity(
            id = "bnss_173", actId = "bnss", numberLabel = "Section 173",
            title = "Information in cognizable cases (FIR & Zero FIR)",
            bareText = "Every information relating to the commission of a cognizable offence, irrespective of the area where the offence is committed, may be given orally or by electronic communication to an officer in charge of a police station.",
            explanation = "Replaces CrPC Section 154. Explicitly codifies Zero FIR and e-FIR (must be signed within 3 days). Police cannot refuse registration where cognizable offence is disclosed.",
            landmarkCases = "Lalita Kumari v. Government of Uttar Pradesh (2013)",
            examTip = "FIR is NOT substantive evidence; it can only corroborate (Sec. 160 BSA) or contradict (Sec. 148 BSA) its maker.",
            sortOrder = 2
        ),
        ActSectionEntity(
            id = "bnss_187", actId = "bnss", numberLabel = "Section 187",
            title = "Procedure when investigation cannot be completed in 24 hours",
            bareText = "Maximum period of detention is 90 days for offences punishable with death, life imprisonment, or 10+ years, and 60 days for other offences. On expiry without chargesheet, accused gains indefeasible right to default bail.",
            explanation = "Replaces CrPC Section 167. Allows staggered police custody (up to 15 days total) within initial 40 or 60 days of detention period.",
            landmarkCases = "Rakesh Kumar Paul v. State of Assam (2017); Bikramjit Singh v. State of Punjab (2020)",
            examTip = "Default bail is an indefeasible fundamental right tied to Article 21 personal liberty.",
            sortOrder = 3
        ),
        // BSA / Evidence
        ActSectionEntity(
            id = "bsa_4", actId = "bsa", numberLabel = "Section 4",
            title = "Relevancy of facts forming part of same transaction (Res Gestae)",
            bareText = "Facts which, though not in issue, are so connected with a fact in issue as to form part of the same transaction, are relevant, whether they occurred at the same time and place or at different times and places.",
            explanation = "Replaces Section 6 of the Evidence Act. Codifies the doctrine of Res Gestae — an exception to the rule against hearsay where spontaneity removes opportunity for fabrication.",
            landmarkCases = "Ratten v. The Queen (1971); Gentela Vijayavardhan Rao v. State of AP (1996)",
            examTip = "Statements must be substantially contemporaneous with the event.",
            sortOrder = 1
        ),
        ActSectionEntity(
            id = "bsa_26", actId = "bsa", numberLabel = "Section 26(a)",
            title = "Dying Declaration",
            bareText = "When the statement is made by a person as to the cause of his death, or as to any of the circumstances of the transaction which resulted in his death, in cases in which the cause of that person's death comes into question.",
            explanation = "Replaces Section 32(1) of Evidence Act. Based on maxim 'Nemo moriturus praesumitur mentire'. Admissible even without expectation of death in Indian law (unlike English law).",
            landmarkCases = "Pakala Narayana Swami v. Emperor (1939); Khushal Rao v. State of Bombay (1958); Laxman v. State of Maharashtra (2002)",
            examTip = "A dying declaration can form the sole basis of conviction without corroboration if found truthful and voluntary.",
            sortOrder = 2
        ),
        ActSectionEntity(
            id = "bsa_63", actId = "bsa", numberLabel = "Section 63",
            title = "Admissibility of Electronic Records",
            bareText = "Notwithstanding anything contained in this Adhiniyam, any information contained in an electronic record which is printed on paper, stored, recorded or copied in optical or magnetic media shall be deemed to be also a document, if accompanied by a valid certificate.",
            explanation = "Replaces Section 65B of the Evidence Act. Requires a Schedule certificate including hash value and device identification, confirmed as mandatory for secondary electronic records.",
            landmarkCases = "Anvar P.V. v. P.K. Basheer (2014); Arjun Panditrao Khotkar v. Kailash Kushanrao Gorantyal (2020)",
            examTip = "Primary electronic evidence (original device produced in court) does NOT require a certificate.",
            sortOrder = 3
        ),
        // CPC
        ActSectionEntity(
            id = "cpc_10", actId = "cpc", numberLabel = "Section 10",
            title = "Stay of Suit (Res Sub Judice)",
            bareText = "No Court shall proceed with the trial of any suit in which the matter in issue is also directly and substantially in issue in a previously instituted suit between the same parties.",
            explanation = "Prevents parallel trials and conflicting decrees. Bars the trial (NOT institution or interim orders like injunctions) of the subsequent suit.",
            landmarkCases = "National Institute of Mental Health v. C. Parameshwara (2005)",
            examTip = "Applies only to suits pending in India; foreign suit does not bar trial of an Indian suit.",
            sortOrder = 1
        ),
        ActSectionEntity(
            id = "cpc_11", actId = "cpc", numberLabel = "Section 11",
            title = "Res Judicata",
            bareText = "No Court shall try any suit or issue in which the matter directly and substantially in issue has been directly and substantially in issue in a former suit between the same parties and has been heard and finally decided by a competent Court.",
            explanation = "Rooted in three maxims: Nemo debet bis vexari pro una et eadem causa, Interest reipublicae ut sit finis litium, and Res judicata pro veritate occipitur. Explanation IV codifies Constructive Res Judicata.",
            landmarkCases = "Satyadhyan Ghosal v. Deorajin Debi (1960); Daryao v. State of UP (1961)",
            examTip = "Applies to execution proceedings (Explanation VII) and writ petitions (except Habeas Corpus).",
            sortOrder = 2
        ),
        // Contract Act
        ActSectionEntity(
            id = "ica_10", actId = "ica", numberLabel = "Section 10",
            title = "What agreements are contracts",
            bareText = "All agreements are contracts if they are made by the free consent of parties competent to contract, for a lawful consideration and with a lawful object, and are not hereby expressly declared to be void.",
            explanation = "Every contract is an agreement, but not every agreement is a contract. Must satisfy intention to create legal obligations (Balfour v. Balfour).",
            landmarkCases = "Balfour v. Balfour (1919); Mohori Bibee v. Dharmodas Ghose (1903)",
            examTip = "Minor's agreement is void ab initio — cannot be ratified upon attaining majority.",
            sortOrder = 1
        ),
        ActSectionEntity(
            id = "ica_56", actId = "ica", numberLabel = "Section 56",
            title = "Agreement to do impossible act (Frustration)",
            bareText = "An agreement to do an act impossible in itself is void. A contract to do an act which, after the contract is made, becomes impossible, or unlawful, becomes void when the act becomes impossible or unlawful.",
            explanation = "Codifies Doctrine of Supervening Impossibility / Frustration. Commercial hardship or bad bargain does NOT discharge a contract.",
            landmarkCases = "Satyabrata Ghose v. Mugneeram Bangur (1954); Taylor v. Caldwell (1863); Energy Watchdog v. CERC (2017)",
            examTip = "Self-induced frustration never discharges a party from liability.",
            sortOrder = 2
        ),
        // TPA
        ActSectionEntity(
            id = "tpa_52", actId = "tpa", numberLabel = "Section 52",
            title = "Transfer of property pending suit (Lis Pendens)",
            bareText = "During the pendency of any suit in which any right to immovable property is directly and specifically in question, the property cannot be transferred or otherwise dealt with by any party so as to affect the rights of any other party thereto.",
            explanation = "Based on 'Pendente lite nihil innovetur'. Does NOT render transfer void — only makes it subservient to the court decree.",
            landmarkCases = "Bellamy v. Sabine (1857); Amit Kumar Shaw v. Farida Khatoon (2005)",
            examTip = "Classic Prelims trick: Section 52 applies even if the purchaser had no notice of the suit.",
            sortOrder = 1
        ),
        // SRA
        ActSectionEntity(
            id = "sra_10", actId = "sra", numberLabel = "Section 10 & 20",
            title = "Specific Performance & Substituted Performance",
            bareText = "After the 2018 Amendment, specific performance of a contract shall be enforced by the court subject to provisions in Sections 11(2), 14, and 16. Section 20 introduces substituted performance through a third party after 30 days' notice.",
            explanation = "Transformed specific performance from a discretionary equitable relief into a mandatory statutory rule, strengthening commercial certainty.",
            landmarkCases = "Kataria Construction v. State; Sughar Singh v. Hari Singh (2021)",
            examTip = "Section 20A bars injunctions interfering with specified infrastructure project contracts.",
            sortOrder = 1
        )
    )

    val books: List<StudyBookEntity> = listOf(
        StudyBookEntity(
            id = "book_const", title = "Indian Constitutional Law",
            author = "M.P. Jain (Digest Edition)", subject = "Constitutional",
            edition = "Exam Summary • Offline", chapterCount = 8,
            summary = "Crisp revision compendium covering Preamble, Citizenship, Fundamental Rights Golden Triangle, DPSPs, Emergency Provisions, Federal Relations, and Writ Jurisdiction.",
            keyChapters = "1. Preamble & Salient Features|2. State under Article 12 & Judicial Review|3. Article 14 & Arbitrariness Doctrine|4. Freedom of Speech & Art. 19(2)|5. Article 21 & Privacy Evolution|6. Writs: Art. 32 vs Art. 226|7. Center-State Legislative Relations|8. Basic Structure & Art. 368",
            readingMinutes = 45
        ),
        StudyBookEntity(
            id = "book_crim", title = "Criminal Law Transition Guide",
            author = "Nyaya Faculty Desk", subject = "Criminal",
            edition = "BNS / BNSS / BSA 2024-26", chapterCount = 6,
            summary = "Side-by-side comparison tables mapping IPC->BNS, CrPC->BNSS, and Evidence->BSA sections with key judicial exam amendments.",
            keyChapters = "1. Structural Shift: IPC to BNS|2. Community Service & Organized Crime|3. Zero FIR, e-FIR & Arrest Safeguards|4. Staggered Police Custody & Default Bail|5. Electronic Evidence Sec. 63 Certificate|6. Important Case Law Continuity Matrix",
            readingMinutes = 35
        ),
        StudyBookEntity(
            id = "book_cpc", title = "Code of Civil Procedure Simplified",
            author = "C.K. Takwani (Revision Notes)", subject = "Civil",
            edition = "Mains + Prelims Digest", chapterCount = 7,
            summary = "Flowcharts and drafting pointers for Jurisdiction, Res Judicata, Pleadings, Written Statement, Set-off vs Counterclaim, Temporary Injunctions, and Execution.",
            keyChapters = "1. Civil Nature Suits (Sec. 9)|2. Res Sub Judice vs Res Judicata|3. Place of Suing & Objections (Sec. 15-21A)|4. Framing of Issues & Pleadings|5. Ex-Parte Decree Remedies (O.9 R.13)|6. Injunctions & Receivership|7. Appeals, Reference, Review & Revision",
            readingMinutes = 40
        ),
        StudyBookEntity(
            id = "book_contract", title = "Law of Contract & Specific Relief",
            author = "Avtar Singh (Key Doctrines)", subject = "Commercial",
            edition = "Updated Post-2018 Amendment", chapterCount = 6,
            summary = "Essential illustrations and English-Indian comparative rulings for offer, consideration, coercion, undue influence, damages, and specific relief.",
            keyChapters = "1. Offer, Acceptance & Revocation|2. Consideration & Privity Exceptions|3. Coercion, Fraud & Misrepresentation|4. Void Agreements & Sec. 27|5. Frustration vs Commercial Hardship|6. Liquidated Damages & Sec. 73-74",
            readingMinutes = 30
        )
    )
}
