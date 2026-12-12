package com.vehicle.information.trending.rtoexam.rto.Task_DataBase;

import com.vehicle.information.trending.rtoexam.rto.Task_Extra.Task_QueConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Curated bank of 40 tricky/psychological-trap RTO exam questions (IDs 9001..9040)
 * across all 7 supported languages.
 * Option lengths and technical plausibility are balanced across all choices,
 * combining legal/numerical precision traps (CMVR tyre depth, Form 29/30/35, Section 50/190/185)
 * with common driving misconceptions so users cannot guess easily.
 */
public final class Task_HardQuestionsBank {

    public static final int HARD_ID_START = 9001;
    public static final int HARD_ID_END = 9040;

    private Task_HardQuestionsBank() {
    }

    public static void ensureHardQuestionsLoaded(Task_DBHandler handler, String language) {
        if (handler == null) return;
        if (!handler.hasQuestionId(HARD_ID_END)) {
            loadHardQuestions(handler, language);
        }
    }

    public static void loadHardQuestions(Task_DBHandler handler, String language) {
        if (handler == null) return;
        List<Task_QueConstructor> items = getHardQuestionsForLanguage(language);
        for (Task_QueConstructor q : items) {
            handler.addQuestion(q);
            handler.addQuestion(q.getId(), q.getQuestion(), q.getAnswer());
        }
    }

    public static List<Task_QueConstructor> getHardQuestionsForLanguage(String language) {
        String lang = language != null ? language.trim().toLowerCase(Locale.US) : "english";
        switch (lang) {
            case "gujarati":
                return getGujaratiHardQuestions();
            case "hindi":
                return getHindiHardQuestions();
            case "marathi":
                return getMarathiHardQuestions();
            case "kannada":
                return getKannadaHardQuestions();
            case "telugu":
                return getTeluguHardQuestions();
            case "tamil":
                return getTamilHardQuestions();
            default:
                return getEnglishHardQuestions();
        }
    }

    private static Task_QueConstructor q(int id, String question, String answer, String opt1, String opt2, String opt3) {
        return new Task_QueConstructor(id, question, answer, opt1, opt2, opt3, "nophoto");
    }

    private static List<Task_QueConstructor> getEnglishHardQuestions() {
        List<Task_QueConstructor> list = new ArrayList<>();
        list.add(q(9001,
                "Under Section 185 of the Motor Vehicles Act, what is the legal blood alcohol concentration (BAC) limit for driving in India?",
                "30 mg per 100 ml of blood",
                "50 mg per 100 ml of blood",
                "30 mg per 100 ml of blood",
                "20 mg per 100 ml of blood"));
        list.add(q(9002,
                "If your car's speed doubles from 40 km/h to 80 km/h, by how much does the braking distance increase?",
                "4 times (quadruples)",
                "2 times (doubles)",
                "3 times (triples)",
                "4 times (quadruples)"));
        list.add(q(9003,
                "What is the penalty for a FIRST offence of drunken driving under the amended Motor Vehicles Act (Section 185)?",
                "₹10,000 fine and/or up to 6 months jail",
                "₹5,000 fine and/or up to 3 months jail",
                "₹10,000 fine and/or up to 6 months jail",
                "₹2,000 fine and 3 months licence hold"));
        list.add(q(9004,
                "What is the minimum age and experience required to obtain a Learner's Licence for a transport vehicle?",
                "20 years with 1 year LMV experience",
                "20 years with 1 year LMV experience",
                "18 years with 1 year LMV experience",
                "21 years with 6 months LMV experience"));
        list.add(q(9005,
                "How long is a Learner's Licence valid, and after how many days can you apply for a permanent driving test?",
                "Valid 6 months; test after 30 days",
                "Valid 1 year; test after 15 days",
                "Valid 6 months; test after 30 days",
                "Valid 3 months; test after 45 days"));
        list.add(q(9006,
                "What is the exact difference between a Flashing Amber and a Flashing Red traffic signal at night?",
                "Amber: slow & caution; Red: full stop first",
                "Amber: full stop; Red: road closed ahead",
                "Amber: yield right; Red: slow & proceed",
                "Amber: slow & caution; Red: full stop first"));
        list.add(q(9007,
                "Under Section 196 of the MV Act, what is the punishment for driving without valid third-party insurance (first offence)?",
                "₹2,000 fine and/or up to 3 months jail",
                "₹2,000 fine and/or up to 3 months jail",
                "₹1,000 fine and/or 1 month community duty",
                "₹5,000 fine and/or 6 months licence ban"));
        list.add(q(9008,
                "When you see a double solid white or yellow center line on the road, what is the strict rule?",
                "No crossing, overtaking or U-turn allowed",
                "No crossing, overtaking or U-turn allowed",
                "May cross only to pass slow two-wheelers",
                "May cross only to turn right into side street"));
        list.add(q(9009,
                "When driving in heavy rain or on wet roads, what minimum following gap should you maintain behind the vehicle ahead?",
                "At least 4 to 6 seconds gap",
                "At least 2 to 3 seconds gap",
                "At least 4 to 6 seconds gap",
                "At least 1 car length per 20 km/h"));
        list.add(q(9010,
                "Under Section 199A of the MV Act, what is the penalty on the vehicle owner/guardian when a minor drives and commits an offence?",
                "₹25,000 fine, 3 yrs jail & 1-yr RC ban",
                "₹10,000 fine, 1 yr jail & 6-mo RC ban",
                "₹15,000 fine and 1-year licence cancel",
                "₹25,000 fine, 3 yrs jail & 1-yr RC ban"));
        list.add(q(9011,
                "Under Indian traffic rules, when is overtaking from the LEFT side legally permitted?",
                "When ahead car turns right from center",
                "Prohibited on every multi-lane road",
                "When ahead car turns right from center",
                "When left lane travels at higher speed"));
        list.add(q(9012,
                "On a narrow steep mountain road where two vehicles cannot pass safely, who has the right of way?",
                "Uphill vehicle gets first right of way",
                "Downhill vehicle gets first right of way",
                "Heavier commercial vehicle goes first",
                "Uphill vehicle gets first right of way"));
        list.add(q(9013,
                "Which RTO form is required specifically for obtaining an NOC to transfer a vehicle to another state?",
                "Form 28",
                "Form 29",
                "Form 28",
                "Form 26"));
        list.add(q(9014,
                "If you permanently move your registered vehicle to another state, within how many months must you apply for re-registration?",
                "Within 12 months",
                "Within 12 months",
                "Within 3 months",
                "Within 6 months"));
        list.add(q(9015,
                "Under Section 194E of the MV Act, what is the penalty for failing to give free passage to an ambulance or fire brigade?",
                "₹10,000 fine and/or up to 6 months jail",
                "₹5,000 fine and/or up to 3 months jail",
                "₹2,000 fine and 3-month licence hold",
                "₹10,000 fine and/or up to 6 months jail"));
        list.add(q(9016,
                "The traffic signal turns Amber when your car has already crossed the stop line inside the junction. What must you do?",
                "Clear the junction carefully without stopping",
                "Stop at the far line if space allows",
                "Apply brakes immediately inside the box",
                "Clear the junction carefully without stopping"));
        list.add(q(9017,
                "While driving through dense fog at night, which headlight setting is both safest and legally recommended?",
                "Use Low Beam along with fog lamps ON",
                "Switch ON High Beam to pierce thick fog",
                "Use Low Beam along with fog lamps ON",
                "Drive with parking and hazard lights ON"));
        list.add(q(9018,
                "As you approach an uncontrolled roundabout (traffic circle) in India, to which vehicles must you yield right of way?",
                "Vehicles already circling from your RIGHT",
                "Vehicles approaching faster from your LEFT",
                "Vehicles already circling from your RIGHT",
                "Vehicles signalling left exit from inside"));
        list.add(q(9019,
                "While descending a long steep mountain slope, why should you keep the vehicle in a low gear instead of neutral?",
                "Low gear provides engine braking control",
                "Neutral coasting keeps brakes cooler downhill",
                "Clutch-pressed coasting improves steering grip",
                "Low gear provides engine braking control"));
        list.add(q(9020,
                "An oncoming vehicle repeatedly flashes its high beam at you on a two-way night highway. What does this primarily mean?",
                "Your lights are dazzling them; dip beam",
                "Police checkpost or accident ahead on road",
                "Your lights are dazzling them; dip beam",
                "Requesting you to maintain right lane edge"));
        list.add(q(9021,
                "Can you halt your car for 2 minutes right near a pedestrian crossing or bus stop if hazard lights are ON?",
                "No, halting there is banned even with hazards",
                "Yes, up to 2 minutes for quick drop-off",
                "No, halting there is banned even with hazards",
                "Yes, if driver remains seated inside car"));
        list.add(q(9022,
                "Is it correct to switch ON hazard (double-indicator) lights while driving forward through heavy monsoon rain?",
                "No, hazards are only for stationary breakdowns",
                "Yes, blinking lights warn trailing cars early",
                "No, hazards are only for stationary breakdowns",
                "Yes, whenever speed drops below 40 km/h"));
        list.add(q(9023,
                "You reach a zebra crossing on an empty road with zero pedestrians in sight. Is overtaking allowed there?",
                "No, overtaking on a zebra crossing is banned",
                "Yes, permitted if zero pedestrians are near",
                "Yes, permitted for two-wheelers at slow speed",
                "No, overtaking on a zebra crossing is banned"));
        list.add(q(9024,
                "At a red traffic light with NO 'Free Left' signboard or green left arrow, may you legally turn left?",
                "No, wait for green light or left arrow",
                "Yes, turning left is always free in India",
                "No, wait for green light or left arrow",
                "Yes, after full stop if cross road is clear"));
        list.add(q(9025,
                "Under Section 129 of the Motor Vehicles Act, who is legally exempt from wearing a protective helmet?",
                "Turban-wearing Sikhs riding a two-wheeler",
                "Pillion riders travelling under 30 km/h",
                "Riders within residential lane roads only",
                "Turban-wearing Sikhs riding a two-wheeler"));
        list.add(q(9026,
                "Your Driving Licence expired yesterday, and Section 15 gives a 30-day renewal grace period. Can you legally drive today?",
                "No, driving after expiry date is illegal",
                "Yes, fully legal during the 30-day period",
                "No, driving after expiry date is illegal",
                "Yes, if online renewal receipt is carried"));
        list.add(q(9027,
                "On a slippery wet road, your car's rear wheels suddenly skid to the LEFT. How should you steer to recover control?",
                "Ease accelerator and steer gently to LEFT",
                "Steer gently to RIGHT to counter the skid",
                "Apply ABS brakes firmly while holding straight",
                "Ease accelerator and steer gently to LEFT"));
        list.add(q(9028,
                "Under Section 43 of the Motor Vehicles Act, how long is a vehicle's Temporary Registration (TR) normally valid?",
                "Valid for 1 month (non-renewable)",
                "Valid for 3 months from invoice date",
                "Valid for 1 month (non-renewable)",
                "Valid for 45 days until RC arrives"));
        list.add(q(9029,
                "When does a brand-new BS-VI private car legally require its very first Pollution Under Control (PUC) certificate?",
                "After 1 year from first registration",
                "After 6 months from first registration",
                "After 1 year from first registration",
                "After 2 years from first registration"));
        list.add(q(9030,
                "Under amended Section 184 of the MV Act, which use of a mobile phone is legally permitted while driving?",
                "Mounted device used solely for navigation",
                "Hands-free voice calls via wireless earbuds",
                "Reading route text while stopped at signals",
                "Mounted device used solely for navigation"));
        list.add(q(9031,
                "Under the Central Motor Vehicles Rules (CMVR), what is the minimum legal tyre tread depth required for motor vehicles?",
                "1.6 mm across main grooves",
                "1.0 mm across main grooves",
                "1.6 mm across main grooves",
                "2.5 mm across main grooves"));
        list.add(q(9032,
                "When towing a broken-down vehicle on Indian roads, what is the maximum permissible towing speed limit?",
                "25 km/h",
                "40 km/h",
                "25 km/h",
                "15 km/h"));
        list.add(q(9033,
                "Under Section 50 of the MV Act, within how many days must vehicle ownership transfer within the SAME state be reported?",
                "Within 14 days of transfer",
                "Within 30 days of transfer",
                "Within 14 days of transfer",
                "Within 45 days of transfer"));
        list.add(q(9034,
                "Under amended Section 190(2) of the MV Act, what is the penalty for driving without a valid PUC certificate (first offence)?",
                "Up to ₹10,000 fine and/or 3 months jail",
                "Up to ₹2,000 fine and/or 1 month jail",
                "Up to ₹10,000 fine and/or 3 months jail",
                "₹5,000 fine and 6 months licence hold"));
        list.add(q(9035,
                "Which pair of RTO forms must be submitted to report and apply for ownership transfer when selling a used car?",
                "Form 29 and Form 30",
                "Form 28 and Form 29",
                "Form 29 and Form 30",
                "Form 26 and Form 35"));
        list.add(q(9036,
                "After paying off your car loan completely, which RTO form is submitted to terminate bank hypothecation (HP) from your RC?",
                "Form 35",
                "Form 34",
                "Form 35",
                "Form 32"));
        list.add(q(9037,
                "What is the maximum validity period of an International Driving Permit (IDP) issued in India?",
                "1 year (or till DL expiry)",
                "3 years (or till DL expiry)",
                "1 year (or till DL expiry)",
                "5 years from date of issue"));
        list.add(q(9038,
                "Under Section 134 of the MV Act, if no police officer is near an injury accident, within how long must you report it?",
                "Within 24 hours",
                "Within 48 hours",
                "Within 24 hours",
                "Within 12 hours"));
        list.add(q(9039,
                "On a two-lane road marked with a broken white line alongside a solid yellow line, when may you cross to overtake?",
                "Only when broken line is on your side",
                "Only when solid line is on your side",
                "Only when broken line is on your side",
                "Whenever cross road is clear for 100 m"));
        list.add(q(9040,
                "For how many years is the Registration Certificate (RC) initially valid for a brand-new private non-transport car in India?",
                "15 years from initial registration",
                "10 years from initial registration",
                "15 years from initial registration",
                "20 years from initial registration"));
        return list;
    }

    private static List<Task_QueConstructor> getGujaratiHardQuestions() {
        List<Task_QueConstructor> list = new ArrayList<>();
        list.add(q(9001,
                "મોટર વ્હીકલ એક્ટ કલમ 185 મુજબ, ભારતમાં વાહન ચલાવતી વખતે લોહીમાં આલ્કોહોલની કાયદેસર મહત્તમ મર્યાદા કેટલી છે?",
                "100 ml લોહીમાં 30 mg આલ્કોહોલ",
                "100 ml લોહીમાં 50 mg આલ્કોહોલ",
                "100 ml લોહીમાં 30 mg આલ્કોહોલ",
                "100 ml લોહીમાં 20 mg આલ્કોહોલ"));
        list.add(q(9002,
                "જો તમારી કારની ઝડપ 40 km/h થી બમણી થઈને 80 km/h થાય, તો બ્રેક માર્યા પછી વાહન ઊભું રહેવાનું અંતર કેટલા ગણું વધશે?",
                "4 ગણું વધી જશે",
                "2 ગણું (બમણું) થશે",
                "3 ગણું થશે",
                "4 ગણું વધી જશે"));
        list.add(q(9003,
                "સુધારેલા મોટર વ્હીકલ એક્ટ (કલમ 185) મુજબ પ્રથમ વખત દારૂ પીને વાહન ચલાવતા પકડાય તો કેટલો દંડ/સજા થાય?",
                "₹10,000 દંડ અને/અથવા 6 મહિના જેલ",
                "₹5,000 દંડ અને 3 મહિનાની જેલ",
                "₹10,000 દંડ અને/અથવા 6 મહિના જેલ",
                "₹2,000 દંડ અને 3 મહિના સસ્પેન્ડ"));
        list.add(q(9004,
                "ટ્રાન્સપોર્ટ (કોમર્શિયલ) વાહનનું લર્નર લાઇસન્સ મેળવવા માટે ઓછામાં ઓછી ઉંમર અને અનુભવ કેટલો જરૂરી છે?",
                "20 વર્ષ અને 1 વર્ષ LMV અનુભવ",
                "20 વર્ષ અને 1 વર્ષ LMV અનુભવ",
                "18 વર્ષ અને 1 વર્ષ LMV અનુભવ",
                "21 વર્ષ અને 6 મહિના LMV અનુભવ"));
        list.add(q(9005,
                "લર્નર લાઇસન્સ કેટલા સમય માટે માન્ય હોય છે અને કાયમી ટેસ્ટ માટે ઓછામાં ઓછા કેટલા દિવસ પછી અરજી કરી શકાય?",
                "6 મહિના માન્ય; 30 દિવસ પછી ટેસ્ટ",
                "1 વર્ષ માન્ય; 15 દિવસ પછી ટેસ્ટ",
                "6 મહિના માન્ય; 30 દિવસ પછી ટેસ્ટ",
                "3 મહિના માન્ય; 45 દિવસ પછી ટેસ્ટ"));
        list.add(q(9006,
                "રાત્રે ઝબકતી પીળી (Flashing Amber) અને ઝબકતી લાલ (Flashing Red) સિગ્નલ લાઇટ વચ્ચે શું તફાવત છે?",
                "પીળી: ધીમે સાવધાનીથી; લાલ: સંપૂર્ણ થોભીને",
                "પીળી: સંપૂર્ણ થોભો; લાલ: પ્રવેશ બંધ",
                "પીળી: જમણે રસ્તો આપો; લાલ: ધીમે ચાલો",
                "પીળી: ધીમે સાવધાનીથી; લાલ: સંપૂર્ણ થોભીને"));
        list.add(q(9007,
                "મોટર વ્હીકલ એક્ટ કલમ 196 મુજબ માન્ય વીમા (Insurance) વગર વાહન ચલાવતા પ્રથમ વખત પકડાય તો શું સજા છે?",
                "₹2,000 દંડ અને/અથવા 3 મહિના જેલ",
                "₹2,000 દંડ અને/અથવા 3 મહિના જેલ",
                "₹1,000 દંડ અને 1 મહિનો ટ્રાફિક સેવા",
                "₹5,000 દંડ અને 6 મહિના લાઇસન્સ બંધ"));
        list.add(q(9008,
                "રસ્તાની વચ્ચે બે સળંગ સફેદ અથવા પીળી લાઇન (Double Solid Line) દોરેલી હોય તો તેનો નિયમ શું છે?",
                "લાઇન ક્રોસ, ઓવરટેક કે U-ટર્ન મનાઈ છે",
                "લાઇન ક્રોસ, ઓવરટેક કે U-ટર્ન મનાઈ છે",
                "માત્ર ધીમા ટુ-વ્હીલર માટે ક્રોસ કરી શકાય",
                "સામેના બાજુના રસ્તે વળવા ક્રોસ કરી શકાય"));
        list.add(q(9009,
                "ભારે વરસાદ અથવા લપસણા રસ્તા પર આગળના વાહનથી ઓછામાં ઓછું કેટલા સેકન્ડનું સુરક્ષિત અંતર રાખવું જોઈએ?",
                "ઓછામાં ઓછું 4 થી 6 સેકન્ડ અંતર",
                "ઓછામાં ઓછું 2 થી 3 સેકન્ડ અંતર",
                "ઓછામાં ઓછું 4 થી 6 સેકન્ડ અંતર",
                "દર 20 km/h એ 1 કારની લંબાઈ"));
        list.add(q(9010,
                "કલમ 199A મુજબ જો સગીર (18 વર્ષથી નાનો) વાહન ચલાવી ગુનો કરે તો વાલી/માલિકને શું સજા થાય છે?",
                "₹25,000 દંડ, 3 વર્ષ જેલ, 1 વર્ષ RC રદ",
                "₹10,000 દંડ, 1 વર્ષ જેલ, 6 માસ RC રદ",
                "₹15,000 દંડ અને 1 વર્ષ લાઇસન્સ રદ",
                "₹25,000 દંડ, 3 વર્ષ જેલ, 1 વર્ષ RC રદ"));
        list.add(q(9011,
                "ભારતીય ટ્રાફિક નિયમો મુજબ ડાબી બાજુ (Left Side) થી ઓવરટેક કરવું ક્યારે કાયદેસર છે?",
                "આગળનું વાહન જમણે વળવા વચ્ચે ખસ્યું હોય",
                "કોઈપણ મલ્ટી-લેન રસ્તા પર ક્યારેય નહીં",
                "આગળનું વાહન જમણે વળવા વચ્ચે ખસ્યું હોય",
                "જ્યારે ડાબી લેન વધુ ઝડપે આગળ ચાલતી હોય"));
        list.add(q(9012,
                "સાંકડા ઢોળાવવાળા પહાડી રસ્તા પર સામસામે બે વાહનો પસાર ન થઈ શકે ત્યારે પહેલા જવાની પ્રાથમિકતા કોની હોય છે?",
                "ઉપર ચઢતા (Uphill) વાહનની પ્રાથમિકતા",
                "નીચે ઉતરતા (Downhill) વાહનની પ્રાથમિકતા",
                "વધારે ભારે ટ્રક કે બસની પ્રાથમિકતા",
                "ઉપર ચઢતા (Uphill) વાહનની પ્રાથમિકતા"));
        list.add(q(9013,
                "વાહનને બીજા રાજ્યમાં ટ્રાન્સફર કરવા માટે NOC મેળવવા કયું RTO ફોર્મ ભરવું પડે?",
                "ફોર્મ 28",
                "ફોર્મ 29",
                "ફોર્મ 28",
                "ફોર્મ 26"));
        list.add(q(9014,
                "જો તમે તમારું વાહન કાયમી ધોરણે બીજા રાજ્યમાં લઈ જાઓ, તો કેટલા મહિનામાં ફરી રજિસ્ટ્રેશન કરાવવું ફરજિયાત છે?",
                "12 મહિનાની અંદર",
                "12 મહિનાની અંદર",
                "3 મહિનાની અંદર",
                "6 મહિનાની અંદર"));
        list.add(q(9015,
                "મોટર વ્હીકલ એક્ટ કલમ 194E મુજબ એમ્બ્યુલન્સ કે ફાયર બ્રિગેડને રસ્તો ન આપવા બદલ કેટલો દંડ/સજા થાય?",
                "₹10,000 દંડ અને/અથવા 6 મહિના જેલ",
                "₹5,000 દંડ અને 3 મહિનાની જેલ",
                "₹2,000 દંડ અને 3 મહિના લાઇસન્સ હોલ્ડ",
                "₹10,000 દંડ અને/અથવા 6 મહિના જેલ"));
        list.add(q(9016,
                "તમારી કાર સ્ટોપ લાઇન પાર કરીને ચાર રસ્તાની વચ્ચે આવી ગઈ હોય અને ત્યારે જ સિગ્નલ પીળો થાય તો શું કરવું?",
                "રોકાયા વગર સાવધાનીથી ચાર રસ્તો પાર કરો",
                "જગ્યા હોય તો સામેની સફેદ લાઇન પાસે થોભો",
                "બોક્સની વચ્ચે જ તરત બ્રેક મારી ઊભા રહો",
                "રોકાયા વગર સાવધાનીથી ચાર રસ્તો પાર કરો"));
        list.add(q(9017,
                "રાત્રે ગાઢ ધુમ્મસ (Fog) માં વાહન ચલાવતી વખતે કઈ હેડલાઇટનો ઉપયોગ સૌથી સુરક્ષિત અને યોગ્ય છે?",
                "લો-બીમ (Low Beam) અને ફોગ લેમ્પ ચાલુ રાખો",
                "ધુમ્મસ ચીરીને જોવા હાઇ-બીમ ચાલુ રાખો",
                "લો-બીમ (Low Beam) અને ફોગ લેમ્પ ચાલુ રાખો",
                "પાર્કિંગ અને હેઝાર્ડ લાઇટ ચાલુ રાખી ચલાવો"));
        list.add(q(9018,
                "ભારતમાં સર્કલ (Roundabout) પાસે પહોંચતી વખતે કઈ બાજુથી આવતા વાહનોને પહેલો રસ્તો આપવો પડે?",
                "જમણી બાજુથી સર્કલમાં આવતા વાહનોને",
                "ડાબી બાજુથી ઝડપથી આવતા વાહનોને",
                "જમણી બાજુથી સર્કલમાં આવતા વાહનોને",
                "ડાબે નીકળવાનું સિગ્નલ આપતા વાહનોને"));
        list.add(q(9019,
                "પહાડી ઢાળ પર નીચે ઉતરતી વખતે ન્યુટ્રલ (Neutral) ગિયરને બદલે નીચા ગિયરમાં ગાડી કેમ ચલાવવી જોઈએ?",
                "નીચા ગિયરમાં એન્જિન બ્રેકિંગ નિયંત્રણ મળે",
                "ન્યુટ્રલ ગિયરમાં બ્રેક ઠંડા અને સુરક્ષિત રહે",
                "ક્લચ દબાવી ઉતરવાથી સ્ટીયરિંગ પકડ સુધરે",
                "નીચા ગિયરમાં એન્જિન બ્રેકિંગ નિયંત્રણ મળે"));
        list.add(q(9020,
                "રાત્રે હાઇવે પર સામેથી આવતો ચાલક વારંવાર હેડલાઇટ ડિપર (Flash) કરે તો તેનો મુખ્ય અર્થ શું હોય છે?",
                "તમારી લાઇટ આંખમાં આવે છે, બીમ નીચો કરો",
                "આગળ પોલીસ ચેકિંગ અથવા અકસ્માતની ચેતવણી",
                "તમારી લાઇટ આંખમાં આવે છે, બીમ નીચો કરો",
                "તમને જમણી લેન કિનારે રહેવા વિનંતી છે"));
        list.add(q(9021,
                "શું તમે હેઝાર્ડ લાઇટ (બંને ઇન્ડિકેટર) ચાલુ રાખીને ઝેબ્રા ક્રોસિંગ કે બસ સ્ટોપ પાસે 2 મિનિટ રોકી શકો?",
                "ના, હેઝાર્ડ લાઇટ સાથે પણ ત્યાં રોકવું મનાઈ છે",
                "હા, ઝડપી ડ્રોપ-ઓફ માટે 2 મિનિટની છૂટ છે",
                "ના, હેઝાર્ડ લાઇટ સાથે પણ ત્યાં રોકવું મનાઈ છે",
                "હા, જો ડ્રાઇવર સીટ પર કોઈ વ્યક્તિ બેઠું હોય"));
        list.add(q(9022,
                "શું ભારે વરસાદમાં આગળ વધતી વખતે કારની હેઝાર્ડ લાઇટ (Double Indicator) ચાલુ રાખવી નિયમ મુજબ સાચી છે?",
                "ના, હેઝાર્ડ લાઇટ માત્ર ઊભેલા બગડેલા વાહન માટે",
                "હા, ઝબકતી લાઇટથી પાછળના વાહનોને ચેતવણી મળે",
                "ના, હેઝાર્ડ લાઇટ માત્ર ઊભેલા બગડેલા વાહન માટે",
                "હા, જ્યારે ઝડપ 40 km/h થી ઓછી થઈ જાય"));
        list.add(q(9023,
                "રસ્તો સાવ ખાલી હોય અને ઝેબ્રા ક્રોસિંગ પર કોઈ પદયાત્રી ન હોય ત્યારે શું ત્યાં ઓવરટેક કરી શકાય?",
                "ના, ઝેબ્રા ક્રોસિંગ પર ઓવરટેક સખત મનાઈ છે",
                "હા, નજીકમાં કોઈ પદયાત્રી ન હોય તો છૂટ છે",
                "હા, માત્ર ધીમા ટુ-વ્હીલર માટે જ છૂટ છે",
                "ના, ઝેબ્રા ક્રોસિંગ પર ઓવરટેક સખત મનાઈ છે"));
        list.add(q(9024,
                "લાલ સિગ્નલ પર 'Free Left' બોર્ડ કે ગ્રીન એરો ન હોય ત્યારે શું તમે કાયદેસર રીતે ડાબે વળી શકો?",
                "ના, ગ્રીન લાઇટ કે એરોની રાહ જોવી પડે",
                "હા, ભારતમાં ડાબો વળાંક હંમેશા ફ્રી હોય છે",
                "ના, ગ્રીન લાઇટ કે એરોની રાહ જોવી પડે",
                "હા, થોભ્યા પછી સામેનો રસ્તો ખાલી હોય તો"));
        list.add(q(9025,
                "મોટર વ્હીકલ એક્ટ કલમ 129 હેઠળ ટુ-વ્હીલર પર હેલ્મેટ પહેરવાથી કોને કાયદેસરની છૂટ મળેલી છે?",
                "પાઘડી પહેરતા શીખ સમુદાયના સવારને",
                "30 km/h થી ઓછી ઝડપે પાછળ બેસનારને",
                "માત્ર રહેણાંક વિસ્તારની શેરીમાં ચલાવનારને",
                "પાઘડી પહેરતા શીખ સમુદાયના સવારને"));
        list.add(q(9026,
                "તમારું ડ્રાઇવિંગ લાઇસન્સ ગઈકાલે એક્સપાયર થયું છે અને રિન્યૂઅલ માટે 30 દિવસની છૂટ હોય તો શું આજે ગાડી ચલાવી શકાય?",
                "ના, એક્સપાયરી તારીખ પછી ચલાવવું ગેરકાયદે છે",
                "હા, 30 દિવસના ગ્રેસ સમયમાં કાયદેસર ચલાવાય",
                "ના, એક્સપાયરી તારીખ પછી ચલાવવું ગેરકાયદે છે",
                "હા, જો ઓનલાઇન રિન્યૂઅલ રસીદ સાથે હોય"));
        list.add(q(9027,
                "ભીના લપસણા રસ્તા પર કારના પાછળના ટાયર અચાનક ડાબી બાજુ લપસે (Skid) તો કાબૂ મેળવવા સ્ટીયરિંગ કઈ બાજુ ફેરવવું?",
                "એક્સિલરેટર છોડી સ્ટીયરિંગ ધીમેથી ડાબે ફેરવો",
                "સ્ટીયરિંગ ધીમેથી જમણી બાજુ ફેરવી કાઉન્ટર કરો",
                "સ્ટીયરિંગ સીધું પકડી મજબૂતીથી ABS બ્રેક લગાવો",
                "એક્સિલરેટર છોડી સ્ટીયરિંગ ધીમેથી ડાબે ફેરવો"));
        list.add(q(9028,
                "મોટર વ્હીકલ એક્ટ કલમ 43 મુજબ નવા વાહનનું ટેમ્પરરી રજિસ્ટ્રેશન (TR) સામાન્ય રીતે કેટલા સમય માટે માન્ય હોય છે?",
                "1 મહિના માટે (રિન્યૂ થતું નથી)",
                "ખરીદીની તારીખથી 3 મહિના માટે",
                "1 મહિના માટે (રિન્યૂ થતું નથી)",
                "કાયમી RC ન આવે ત્યાં સુધી 45 દિવસ"));
        list.add(q(9029,
                "નવી ખરીદેલી BS-VI પ્રાઇવેટ કાર માટે સૌપ્રથમ PUC (પોલ્યુશન) સર્ટિફિકેટ ક્યારે કઢાવવું ફરજિયાત છે?",
                "પ્રથમ રજિસ્ટ્રેશનના 1 વર્ષ પૂર્ણ થયા બાદ",
                "પ્રથમ રજિસ્ટ્રેશનના 6 મહિના પૂર્ણ થયા બાદ",
                "પ્રથમ રજિસ્ટ્રેશનના 1 વર્ષ પૂર્ણ થયા બાદ",
                "પ્રથમ રજિસ્ટ્રેશનના 2 વર્ષ પૂર્ણ થયા બાદ"));
        list.add(q(9030,
                "સુધારેલી કલમ 184 મુજબ ડ્રાઇવિંગ કરતી વખતે મોબાઇલ ફોનનો કયો ઉપયોગ કાયદેસર રીતે માન્ય છે?",
                "માત્ર નેવિગેશન માટે ડેશબોર્ડ પર ફિટ રાખેલ ફોન",
                "વાયરલેસ ઇયરબડથી હેન્ડ્સ-ફ્રી વોઇસ ફોન કોલ",
                "લાલ સિગ્નલ પર રોકાઈને મેપ કે મેસેજ વાંચવા",
                "માત્ર નેવિગેશન માટે ડેશબોર્ડ પર ફિટ રાખેલ ફોન"));
        list.add(q(9031,
                "સેન્ટ્રલ મોટર વ્હીકલ્સ રૂલ્સ (CMVR) મુજબ વાહનના ટાયરના ગ્રુવ્સમાં ઓછામાં ઓછી કેટલી ટ્રેડ ડેપ્થ હોવી ફરજિયાત છે?",
                "ઓછામાં ઓછી 1.6 mm",
                "ઓછામાં ઓછી 1.0 mm",
                "ઓછામાં ઓછી 1.6 mm",
                "ઓછામાં ઓછી 2.5 mm"));
        list.add(q(9032,
                "ભારતીય રસ્તાઓ પર બગડેલા વાહનને ટોઇંગ (Towing) કરીને લઈ જતી વખતે મહત્તમ કાયદેસર ઝડપ મર્યાદા કેટલી છે?",
                "25 km/h",
                "40 km/h",
                "25 km/h",
                "15 km/h"));
        list.add(q(9033,
                "મોટર વ્હીકલ એક્ટ કલમ 50 મુજબ, એક જ રાજ્યની અંદર વાહન માલિકી ટ્રાન્સફરની જાણ કેટલા દિવસમાં કરવી ફરજિયાત છે?",
                "ટ્રાન્સફરના 14 દિવસની અંદર",
                "ટ્રાન્સફરના 30 દિવસની અંદર",
                "ટ્રાન્સફરના 14 દિવસની અંદર",
                "ટ્રાન્સફરના 45 દિવસની અંદર"));
        list.add(q(9034,
                "સુધારેલા મોટર વ્હીકલ એક્ટ કલમ 190(2) મુજબ માન્ય PUC સર્ટિફિકેટ વગર વાહન ચલાવવાનો પ્રથમ વખતનો દંડ શું છે?",
                "₹10,000 સુધી દંડ અને/અથવા 3 મહિના જેલ",
                "₹2,000 સુધી દંડ અને/અથવા 1 મહિનો જેલ",
                "₹10,000 સુધી દંડ અને/અથવા 3 મહિના જેલ",
                "₹5,000 દંડ અને 6 મહિના લાઇસન્સ સસ્પેન્ડ"));
        list.add(q(9035,
                "જૂની કાર ખરીદતી કે વેચતી વખતે માલિકી ટ્રાન્સફર (Ownership Transfer) માટે કયા બે RTO ફોર્મ ભરવા જરૂરી છે?",
                "ફોર્મ 29 અને ફોર્મ 30",
                "ફોર્મ 28 અને ફોર્મ 29",
                "ફોર્મ 29 અને ફોર્મ 30",
                "ફોર્મ 26 અને ફોર્મ 35"));
        list.add(q(9036,
                "કાર લોન પૂરી ભર્યા પછી RC બુકમાંથી બેંક હાઇપોથેકેશન (HP) રદ કરાવવા કયું RTO ફોર્મ જમા કરવું પડે?",
                "ફોર્મ 35",
                "ફોર્મ 34",
                "ફોર્મ 35",
                "ફોર્મ 32"));
        list.add(q(9037,
                "ભારતમાં ઈશ્યૂ થયેલા ઈન્ટરનેશનલ ડ્રાઇવિંગ પરમિટ (IDP) ની મહત્તમ માન્યતા કેટલા સમયની હોય છે?",
                "1 વર્ષ (અથવા DL સમાપ્તિ સુધી)",
                "3 વર્ષ (અથવા DL સમાપ્તિ સુધી)",
                "1 વર્ષ (અથવા DL સમાપ્તિ સુધી)",
                "ઈશ્યૂ તારીખથી 5 વર્ષ સુધી"));
        list.add(q(9038,
                "કલમ 134 મુજબ ઈજાગ્રસ્ત અકસ્માત સમયે ત્યાં પોલીસ હાજર ન હોય તો કેટલા કલાકની અંદર નજીકના પોલીસ સ્ટેશનમાં જાણ કરવી પડે?",
                "24 કલાકની અંદર",
                "48 કલાકની અંદર",
                "24 કલાકની અંદર",
                "12 કલાકની અંદર"));
        list.add(q(9039,
                "બે-લેનના રસ્તા પર વચ્ચે એક તૂટક સફેદ લાઇન અને તેની બાજુમાં સળંગ પીળી લાઇન હોય તો ક્યારે ઓવરટેક કરી શકાય?",
                "જ્યારે તમારી બાજુ તૂટક લાઇન હોય ત્યારે જ",
                "જ્યારે તમારી બાજુ સળંગ લાઇન હોય ત્યારે જ",
                "જ્યારે તમારી બાજુ તૂટક લાઇન હોય ત્યારે જ",
                "જ્યારે સામેનો રસ્તો 100 મીટર સુધી ખાલી હોય"));
        list.add(q(9040,
                "ભારતમાં નવી ખરીદેલી પ્રાઇવેટ (Non-Transport) કારની રજિસ્ટ્રેશન સર્ટિફિકેટ (RC) શરૂઆતમાં કેટલા વર્ષ માટે માન્ય હોય છે?",
                "પ્રથમ રજિસ્ટ્રેશનથી 15 વર્ષ",
                "પ્રથમ રજિસ્ટ્રેશનથી 10 વર્ષ",
                "પ્રથમ રજિસ્ટ્રેશનથી 15 વર્ષ",
                "પ્રથમ રજિસ્ટ્રેશનથી 20 વર્ષ"));
        return list;
    }

    private static List<Task_QueConstructor> getHindiHardQuestions() {
        List<Task_QueConstructor> list = new ArrayList<>();
        list.add(q(9001,
                "मोटर वाहन अधिनियम की धारा 185 के तहत, भारत में वाहन चलाते समय रक्त में अल्कोहल की कानूनी सीमा क्या है?",
                "100 ml रक्त में 30 mg अल्कोहल",
                "100 ml रक्त में 50 mg अल्कोहल",
                "100 ml रक्त में 30 mg अल्कोहल",
                "100 ml रक्त में 20 mg अल्कोहल"));
        list.add(q(9002,
                "यदि आपकी कार की गति 40 km/h से दोगुनी होकर 80 km/h हो जाए, तो ब्रेक लगाने के बाद रुकने की दूरी कितनी बढ़ेगी?",
                "4 गुना हो जाएगी",
                "2 गुना (दोगुनी) होगी",
                "3 गुना होगी",
                "4 गुना हो जाएगी"));
        list.add(q(9003,
                "संशोधित मोटर वाहन अधिनियम (धारा 185) के अनुसार पहली बार शराब पीकर गाड़ी चलाने पर क्या दंड है?",
                "₹10,000 जुर्माना और/या 6 महीने जेल",
                "₹5,000 जुर्माना और 3 महीने की जेल",
                "₹10,000 जुर्माना और/या 6 महीने जेल",
                "₹2,000 जुर्माना और 3 महीने निलंबन"));
        list.add(q(9004,
                "ट्रांसपोर्ट (कमर्शियल) वाहन के लर्नर लाइसेंस के लिए न्यूनतम आयु और अनुभव कितना आवश्यक है?",
                "20 वर्ष और 1 वर्ष LMV अनुभव",
                "20 वर्ष और 1 वर्ष LMV अनुभव",
                "18 वर्ष और 1 वर्ष LMV अनुभव",
                "21 वर्ष और 6 महीने LMV अनुभव"));
        list.add(q(9005,
                "लर्नर लाइसेंस की वैधता कितनी होती है और स्थायी लाइसेंस टेस्ट के लिए कितने दिन बाद आवेदन किया जा सकता है?",
                "6 महीने वैध; 30 दिन बाद टेस्ट",
                "1 वर्ष वैध; 15 दिन बाद टेस्ट",
                "6 महीने वैध; 30 दिन बाद टेस्ट",
                "3 महीने वैध; 45 दिन बाद टेस्ट"));
        list.add(q(9006,
                "रात में चमकती पीली (Flashing Amber) और चमकती लाल (Flashing Red) ट्रैफिक लाइट में क्या अंतर है?",
                "पीली: धीमे सावधानी से; लाल: पूरा रुकें",
                "पीली: पूरा रुकें; लाल: प्रवेश निषेध",
                "पीली: दाईं ओर रास्ता दें; लाल: धीमे चलें",
                "पीली: धीमे सावधानी से; लाल: पूरा रुकें"));
        list.add(q(9007,
                "मोटर वाहन अधिनियम की धारा 196 के तहत बिना वैध बीमा (Insurance) वाहन चलाने पर पहली बार क्या सजा है?",
                "₹2,000 जुर्माना और/या 3 महीने जेल",
                "₹2,000 जुर्माना और/या 3 महीने जेल",
                "₹1,000 जुर्माना और 1 महीने ट्रैफिक सेवा",
                "₹5,000 जुर्माना और 6 महीने लाइसेंस बंद"));
        list.add(q(9008,
                "सड़क के बीच दो लगातार सफेद या पीली लाइन (Double Solid Line) होने पर क्या नियम लागू होता है?",
                "पार करना, ओवरटेक या यू-टर्न मना है",
                "पार करना, ओवरटेक या यू-टर्न मना है",
                "सिर्फ धीमे दोपहिया को ओवरटेक कर सकते हैं",
                "दाईं गली में मुड़ने के लिए पार कर सकते हैं"));
        list.add(q(9009,
                "तेज बारिश या फिसलन भरी सड़क पर आगे चल रहे वाहन से कम से कम कितने सेकंड की दूरी रखनी चाहिए?",
                "कम से कम 4 से 6 सेकंड की दूरी",
                "कम से कम 2 से 3 सेकंड की दूरी",
                "कम से कम 4 से 6 सेकंड की दूरी",
                "हर 20 km/h पर 1 कार की लंबाई"));
        list.add(q(9010,
                "धारा 199A के तहत नाबालिग द्वारा वाहन चलाकर अपराध करने पर वाहन मालिक/अभिभावक को क्या सजा होती है?",
                "₹25,000 जुर्माना, 3 साल जेल, 1 साल RC रद्द",
                "₹10,000 जुर्माना, 1 साल जेल, 6 माह RC रद्द",
                "₹15,000 जुर्माना और 1 साल लाइसेंस रद्द",
                "₹25,000 जुर्माना, 3 साल जेल, 1 साल RC रद्द"));
        list.add(q(9011,
                "भारतीय ट्रैफिक नियमों के अनुसार बाईं ओर (Left Side) से ओवरटेक करना कब कानूनी रूप से मान्य है?",
                "जब आगे वाहन दाएं मुड़ने को बीच में हो",
                "किसी भी मल्टी-लेन सड़क पर कभी नहीं",
                "जब आगे वाहन दाएं मुड़ने को बीच में हो",
                "जब बाईं लेन अधिक तेज गति से चल रही हो"));
        list.add(q(9012,
                "संकरी पहाड़ी चढ़ाई पर जब दो वाहन एक साथ न गुजर सकें, तो आगे बढ़ने का पहला अधिकार किसका होता है?",
                "ऊपर चढ़ते (Uphill) वाहन का अधिकार",
                "नीचे उतरते (Downhill) वाहन का अधिकार",
                "भारी ट्रक या बस वाहन का अधिकार",
                "ऊपर चढ़ते (Uphill) वाहन का अधिकार"));
        list.add(q(9013,
                "वाहन को दूसरे राज्य में स्थानांतरित करने हेतु NOC के लिए कौन सा RTO फॉर्म भरा जाता है?",
                "फॉर्म 28",
                "फॉर्म 29",
                "फॉर्म 28",
                "फॉर्म 26"));
        list.add(q(9014,
                "यदि आप अपना पंजीकृत वाहन स्थायी रूप से दूसरे राज्य में ले जाते हैं, तो कितने महीनों में पुनः पंजीकरण कराना अनिवार्य है?",
                "12 महीनों के भीतर",
                "12 महीनों के भीतर",
                "3 महीनों के भीतर",
                "6 महीनों के भीतर"));
        list.add(q(9015,
                "मोटर वाहन अधिनियम धारा 194E के तहत एम्बुलेंस या फायर ब्रिगेड को रास्ता न देने पर क्या दंड है?",
                "₹10,000 जुर्माना और/या 6 महीने जेल",
                "₹5,000 जुर्माना और/या 3 महीने जेल",
                "₹2,000 जुर्माना और 3 महीने लाइसेंस होल्ड",
                "₹10,000 जुर्माना और/या 6 महीने जेल"));
        list.add(q(9016,
                "जब आपकी कार स्टॉप लाइन पार कर चौराहे के बीच पहुँच गई हो और तभी लाइट पीली हो जाए, तो क्या करना चाहिए?",
                "बिना रुके सावधानी से चौराहा पार करें",
                "जगह होने पर सामने की लाइन पर रुक जाएं",
                "चौराहे के बॉक्स के भीतर तुरंत ब्रेक लगाएं",
                "बिना रुके सावधानी से चौराहा पार करें"));
        list.add(q(9017,
                "रात में घने कोहरे (Fog) में गाड़ी चलाते समय कौन सी हेडलाइट सेटिंग सबसे सुरक्षित और कानूनी रूप से सही है?",
                "लो-बीम (Low Beam) के साथ फॉग लैंप ऑन रखें",
                "कोहरा चीरकर देखने को हाई-बीम ऑन रखें",
                "लो-बीम (Low Beam) के साथ फॉग लैंप ऑन रखें",
                "पार्किंग और हैज़र्ड लाइट ऑन रखकर चलाएं"));
        list.add(q(9018,
                "भारत में गोल चक्कर (Roundabout) में प्रवेश करते समय आपको किन वाहनों को पहले रास्ता देना होगा?",
                "दाईं ओर से चक्कर में आ रहे वाहनों को",
                "बाईं ओर से तेजी से आ रहे वाहनों को",
                "दाईं ओर से चक्कर में आ रहे वाहनों को",
                "अंदर से बाएं निकलने का संकेत देते वाहनों को"));
        list.add(q(9019,
                "पहाड़ी ढलान से नीचे उतरते समय न्यूट्रल (Neutral) की बजाय कम गियर (Low Gear) में गाड़ी क्यों रखनी चाहिए?",
                "लो गियर सुरक्षित इंजन ब्रेकिंग नियंत्रण देता है",
                "न्यूट्रल में उतरने पर ब्रेक अधिक ठंडे रहते हैं",
                "क्लच दबाकर उतरने से स्टीयरिंग नियंत्रण सुधरता है",
                "लो गियर सुरक्षित इंजन ब्रेकिंग नियंत्रण देता है"));
        list.add(q(9020,
                "रात में हाईवे पर सामने से आ रहा वाहन बार-बार हाई-बीम फ्लैश (Dipper) कर रहा है। इसका मुख्य अर्थ क्या है?",
                "आपकी लाइट आँखों में लग रही है; बीम डिम करें",
                "आगे पुलिस चेकिंग या दुर्घटना की चेतावनी दे रहे हैं",
                "आपकी लाइट आँखों में लग रही है; बीम डिम करें",
                "आपसे दाईं लेन के किनारे बने रहने का अनुरोध है"));
        list.add(q(9021,
                "क्या आप हैज़र्ड लाइट (दोनों इंडिकेटर) ऑन करके जेब्रा क्रॉसिंग या बस स्टॉप के पास 2 मिनट गाड़ी रोक सकते हैं?",
                "नहीं, हैज़र्ड लाइट ऑन होने पर भी वहां रुकना मना है",
                "हाँ, तुरंत सवारी उतारने हेतु 2 मिनट की छूट है",
                "नहीं, हैज़र्ड लाइट ऑन होने पर भी वहां रुकना मना है",
                "हाँ, यदि ड्राइवर सीट पर कोई व्यक्ति बैठा रहे"));
        list.add(q(9022,
                "क्या तेज मानसूनी बारिश में गाड़ी चलाते समय हैज़र्ड लाइट (Double Indicator) ऑन रखना नियम के अनुसार सही है?",
                "नहीं, हैज़र्ड लाइट केवल रुके खराब वाहन के लिए है",
                "हाँ, चमकती लाइट से पीछे की गाड़ियों को चेतावनी मिलती है",
                "नहीं, हैज़र्ड लाइट केवल रुके खराब वाहन के लिए है",
                "हाँ, जब हाईवे पर गति 40 km/h से कम हो जाए"));
        list.add(q(9023,
                "सड़क पूरी तरह खाली है और जेब्रा क्रॉसिंग पर कोई पैदल यात्री नहीं है। क्या वहां ओवरटेक करना वैध है?",
                "नहीं, जेब्रा क्रॉसिंग पर ओवरटेक करना वर्जित है",
                "हाँ, पास में कोई पैदल यात्री न हो तो अनुमति है",
                "हाँ, केवल धीमे दोपहिया वाहनों को अनुमति है",
                "नहीं, जेब्रा क्रॉसिंग पर ओवरटेक करना वर्जित है"));
        list.add(q(9024,
                "लाल बत्ती पर यदि 'Free Left' बोर्ड या हरा बायाँ तीर न लगा हो, तो क्या आप कानूनी रूप से बाएं मुड़ सकते हैं?",
                "नहीं, हरी लाइट या बाएं तीर का इंतजार करें",
                "हाँ, भारत में बायां मोड़ हमेशा फ्री होता है",
                "नहीं, हरी लाइट या बाएं तीर का इंतजार करें",
                "हाँ, पूरा रुकने के बाद सामने सड़क खाली होने पर"));
        list.add(q(9025,
                "मोटर वाहन अधिनियम की धारा 129 के तहत दोपहिया वाहन पर हेलमेट पहनने से किसे कानूनी छूट प्राप्त है?",
                "पगड़ी पहनने वाले सिख दोपहिया सवार को",
                "30 km/h से कम गति पर पीछे बैठने वाले को",
                "केवल रिहायशी गली में चलाने वाले सवार को",
                "पगड़ी पहनने वाले सिख दोपहिया सवार को"));
        list.add(q(9026,
                "आपका ड्राइविंग लाइसेंस कल समाप्त हुआ है और धारा 15 में 30 दिन की नवीनीकरण छूट है। क्या आप आज चला सकते हैं?",
                "नहीं, समाप्ति तिथि के बाद गाड़ी चलाना अवैध है",
                "हाँ, 30 दिन की ग्रेस अवधि में चलाना वैध है",
                "नहीं, समाप्ति तिथि के बाद गाड़ी चलाना अवैध है",
                "हाँ, यदि ऑनलाइन रिन्यूअल रसीद साथ में हो"));
        list.add(q(9027,
                "गीली सड़क पर कार के पिछले पहिये अचानक बाईं (LEFT) ओर फिसल जाएं, तो नियंत्रण पाने के लिए स्टीयरिंग किधर घुमाएं?",
                "एक्सीलेटर छोड़ें और स्टीयरिंग धीरे से बाईं ओर मोड़ें",
                "फिसलन रोकने को स्टीयरिंग धीरे से दाईं ओर मोड़ें",
                "स्टीयरिंग सीधा पकड़कर मजबूती से ABS ब्रेक लगाएं",
                "एक्सीलेटर छोड़ें और स्टीयरिंग धीरे से बाईं ओर मोड़ें"));
        list.add(q(9028,
                "मोटर वाहन अधिनियम की धारा 43 के अनुसार नए वाहन का अस्थायी पंजीकरण (TR) सामान्यतः कितने समय तक वैध होता है?",
                "1 महीने के लिए वैध (अवधि नहीं बढ़ती)",
                "खरीद की तारीख से 3 महीने के लिए वैध",
                "1 महीने के लिए वैध (अवधि नहीं बढ़ती)",
                "स्थायी RC आने तक 45 दिनों के लिए वैध"));
        list.add(q(9029,
                "ब्रांड-नई BS-VI निजी कार को अपना पहला प्रदूषण नियंत्रण (PUC) प्रमाणपत्र कानूनी रूप से कब बनवाना अनिवार्य है?",
                "प्रथम पंजीकरण की तारीख से 1 वर्ष बाद",
                "प्रथम पंजीकरण की तारीख से 6 महीने बाद",
                "प्रथम पंजीकरण की तारीख से 1 वर्ष बाद",
                "प्रथम पंजीकरण की तारीख से 2 वर्ष बाद"));
        list.add(q(9030,
                "संशोधित धारा 184 के तहत ड्राइविंग करते समय मोबाइल फोन का कौन सा उपयोग कानूनी रूप से मान्य है?",
                "डैशबोर्ड पर लगा फोन केवल नेविगेशन हेतु",
                "वायरलेस ईयरबड से हैंड्स-फ्री वॉयस कॉल करना",
                "लाल सिग्नल पर रुककर मैप या संदेश पढ़ना",
                "डैशबोर्ड पर लगा फोन केवल नेविगेशन हेतु"));
        list.add(q(9031,
                "केंद्रीय मोटर वाहन नियम (CMVR) के अनुसार मोटर वाहनों के टायर में न्यूनतम कानूनी ट्रेड गहराई कितनी होनी चाहिए?",
                "कम से कम 1.6 mm",
                "कम से कम 1.0 mm",
                "कम से कम 1.6 mm",
                "कम से कम 2.5 mm"));
        list.add(q(9032,
                "भारतीय सड़कों पर खराब वाहन को टोइंग (Towing) करते समय अधिकतम अनुमत गति सीमा कितनी होती है?",
                "25 km/h",
                "40 km/h",
                "25 km/h",
                "15 km/h"));
        list.add(q(9033,
                "मोटर वाहन अधिनियम की धारा 50 के तहत एक ही राज्य के भीतर वाहन स्वामित्व हस्तांतरण की सूचना कितने दिनों में देनी होती है?",
                "हस्तांतरण के 14 दिनों के भीतर",
                "हस्तांतरण के 30 दिनों के भीतर",
                "हस्तांतरण के 14 दिनों के भीतर",
                "हस्तांतरण के 45 दिनों के भीतर"));
        list.add(q(9034,
                "संशोधित धारा 190(2) के तहत बिना वैध PUC प्रमाणपत्र वाहन चलाने पर पहली बार में अधिकतम कितना दंड है?",
                "₹10,000 तक जुर्माना और/या 3 माह जेल",
                "₹2,000 तक जुर्माना और/या 1 माह जेल",
                "₹10,000 तक जुर्माना और/या 3 माह जेल",
                "₹5,000 जुर्माना और 6 माह लाइसेंस निलंबन"));
        list.add(q(9035,
                "पुरानी कार खरीदते या बेचते समय स्वामित्व हस्तांतरण (Ownership Transfer) के लिए किन दो RTO फॉर्म की आवश्यकता होती है?",
                "फॉर्म 29 और फॉर्म 30",
                "फॉर्म 28 और फॉर्म 29",
                "फॉर्म 29 और फॉर्म 30",
                "फॉर्म 26 और फॉर्म 35"));
        list.add(q(9036,
                "कार लोन पूरा चुकाने के बाद RC से बैंक का हाइपोथेकेशन (HP) हटवाने के लिए कौन सा RTO फॉर्म जमा करना होता है?",
                "फॉर्म 35",
                "फॉर्म 34",
                "फॉर्म 35",
                "फॉर्म 32"));
        list.add(q(9037,
                "भारत में जारी होने वाले अंतर्राष्ट्रीय ड्राइविंग परमिट (IDP) की अधिकतम वैधता अवधि कितनी होती है?",
                "1 वर्ष (या DL समाप्ति तक)",
                "3 वर्ष (या DL समाप्ति तक)",
                "1 वर्ष (या DL समाप्ति तक)",
                "जारी होने की तारीख से 5 वर्ष"));
        list.add(q(9038,
                "धारा 134 के तहत घायल दुर्घटना के समय पुलिस अधिकारी न होने पर कितने समय में नजदीकी पुलिस थाने को सूचित करना अनिवार्य है?",
                "24 घंटे के भीतर",
                "48 घंटे के भीतर",
                "24 घंटे के भीतर",
                "12 घंटे के भीतर"));
        list.add(q(9039,
                "दो-लेन सड़क पर एक टूटी सफेद लाइन और साथ में एक लगातार पीली लाइन बनी हो, तो ओवरटेक के लिए लाइन कब पार कर सकते हैं?",
                "केवल जब आपकी तरफ टूटी लाइन बनी हो",
                "केवल जब आपकी तरफ लगातार लाइन बनी हो",
                "केवल जब आपकी तरफ टूटी लाइन बनी हो",
                "जब सामने की सड़क 100 मीटर तक खाली दिखे"));
        list.add(q(9040,
                "भारत में नई खरीदी गई निजी (Non-Transport) कार का पंजीकरण प्रमाणपत्र (RC) प्रारंभ में कितने वर्षों के लिए वैध होता है?",
                "प्रथम पंजीकरण से 15 वर्ष",
                "प्रथम पंजीकरण से 10 वर्ष",
                "प्रथम पंजीकरण से 15 वर्ष",
                "प्रथम पंजीकरण से 20 वर्ष"));
        return list;
    }

    private static List<Task_QueConstructor> getMarathiHardQuestions() {
        List<Task_QueConstructor> list = new ArrayList<>();
        list.add(q(9001,
                "मोटार वाहन कायदा कलम 185 नुसार, भारतात वाहन चालवताना रक्तातील अल्कोहोलची कायदेशीर मर्यादा किती आहे?",
                "100 ml रक्तामध्ये 30 mg अल्कोहोल",
                "100 ml रक्तामध्ये 50 mg अल्कोहोल",
                "100 ml रक्तामध्ये 30 mg अल्कोहोल",
                "100 ml रक्तामध्ये 20 mg अल्कोहोल"));
        list.add(q(9002,
                "तुमच्या कारचा वेग 40 km/h वरून दुप्पट म्हणजे 80 km/h झाल्यास, ब्रेक दाबल्यानंतर थांबण्याचे अंतर किती पटीने वाढते?",
                "4 पटीने वाढते",
                "2 पटीने (दुप्पट) होते",
                "3 पटीने होते",
                "4 पटीने वाढते"));
        list.add(q(9003,
                "सुधारित मोटार वाहन कायद्यानुसार (कलम 185) पहिल्यांदाच दारू पिऊन वाहन चालवल्यास काय शिक्षा होते?",
                "₹10,000 दंड आणि/किंवा 6 महिने तुरुंगवास",
                "₹5,000 दंड आणि 3 महिने तुरुंगवास",
                "₹10,000 दंड आणि/किंवा 6 महिने तुरुंगवास",
                "₹2,000 दंड आणि 3 महिने परवाना निलंबन"));
        list.add(q(9004,
                "ट्रान्सपोर्ट (व्यावसायिक) वाहनाच्या शिकाऊ परवान्यासाठी किमान वय आणि अनुभव किती आवश्यक आहे?",
                "20 वर्षे आणि 1 वर्षाचा LMV अनुभव",
                "20 वर्षे आणि 1 वर्षाचा LMV अनुभव",
                "18 वर्षे आणि 1 वर्षाचा LMV अनुभव",
                "21 वर्षे आणि 6 महिने LMV अनुभव"));
        list.add(q(9005,
                "शिकाऊ परवाना किती काळ वैध असतो आणि कायमस्वरूपी चाचणीसाठी किमान किती दिवसांनी अर्ज करता येतो?",
                "6 महिने वैध; 30 दिवसांनंतर चाचणी",
                "1 वर्ष वैध; 15 दिवसांनंतर चाचणी",
                "6 महिने वैध; 30 दिवसांनंतर चाचणी",
                "3 महिने वैध; 45 दिवसांनंतर चाचणी"));
        list.add(q(9006,
                "रात्रीच्या वेळी लुकलुकणारा पिवळा (Flashing Amber) आणि लुकलुकणारा लाल (Flashing Red) सिग्नल यातील फरक काय?",
                "पिवळा: सावध हळू; लाल: पूर्ण थांबा",
                "पिवळा: पूर्ण थांबा; लाल: प्रवेश बंद",
                "पिवळा: उजवीकडे मार्ग द्या; लाल: हळू चला",
                "पिवळा: सावध हळू; लाल: पूर्ण थांबा"));
        list.add(q(9007,
                "कलम 196 नुसार वैध विम्याशिवाय (Insurance) वाहन चालवताना पहिल्यांदा पकडल्यास कोणती शिक्षा होते?",
                "₹2,000 दंड आणि/किंवा 3 महिने तुरुंगवास",
                "₹2,000 दंड आणि/किंवा 3 महिने तुरुंगवास",
                "₹1,000 दंड आणि 1 महिना वाहतूक सेवा",
                "₹5,000 दंड आणि 6 महिने परवाना बंद"));
        list.add(q(9008,
                "रस्त्याच्या मध्यभागी दोन अखंड पांढऱ्या किंवा पिवळ्या रेषा (Double Solid Line) असल्यास नियम काय आहे?",
                "ओलांडणे, ओव्हरटेक व यू-टर्न मनाई",
                "ओलांडणे, ओव्हरटेक व यू-टर्न मनाई",
                "फक्त हळू दुचाकीसाठी ओलांडता येते",
                "उजव्या गल्लीत वळण्यासाठी ओलांडता येते"));
        list.add(q(9009,
                "मुसळधार पावसात किंवा निसरड्या रस्त्यावर पुढील वाहनापासून किमान किती सेकंदांचे अंतर ठेवावे?",
                "किमान 4 ते 6 सेकंदांचे सुरक्षित अंतर",
                "किमान 2 ते 3 सेकंदांचे सुरक्षित अंतर",
                "किमान 4 ते 6 सेकंदांचे सुरक्षित अंतर",
                "प्रत्येक 20 km/h ला 1 कारची लांबी"));
        list.add(q(9010,
                "कलम 199A नुसार अल्पवयीन मुलाने वाहन चालवून गुन्हा केल्यास वाहन मालक/पालकांना काय शिक्षा होते?",
                "₹25,000 दंड, 3 वर्षे तुरुंगवास, 1 वर्ष RC रद्द",
                "₹10,000 दंड, 1 वर्ष तुरुंगवास, 6 माह RC रद्द",
                "₹15,000 दंड आणि 1 वर्ष परवाना रद्द",
                "₹25,000 दंड, 3 वर्षे तुरुंगवास, 1 वर्ष RC रद्द"));
        list.add(q(9011,
                "भारतीय वाहतूक नियमांनुसार डाव्या बाजूने (Left Side) ओव्हरटेक करणे केव्हा कायदेशीर असते?",
                "पुढील वाहन उजवीकडे वळण्यास मध्यभागी असल्यास",
                "कोणत्याही मल्टी-लेन रस्त्यावर कधीच नाही",
                "पुढील वाहन उजवीकडे वळण्यास मध्यभागी असल्यास",
                "जेव्हा डावी लेन जास्त वेगाने पुढे जात असेल"));
        list.add(q(9012,
                "अरुंद डोंगराळ चढावावर दोन वाहने एकत्र जाऊ शकत नसतील तर कोणाचा जाण्याचा पहिला अधिकार असतो?",
                "वर चढणाऱ्या (Uphill) वाहनाचा अधिकार",
                "खाली उतरणाऱ्या (Downhill) वाहनाचा अधिकार",
                "जड व्यावसायिक ट्रक किंवा बसचा अधिकार",
                "वर चढणाऱ्या (Uphill) वाहनाचा अधिकार"));
        list.add(q(9013,
                "वाहन दुसऱ्या राज्यात हस्तांतरित करण्यासाठी NOC मिळवण्याकरिता कोणता RTO फॉर्म भरावा लागतो?",
                "फॉर्म 28",
                "फॉर्म 29",
                "फॉर्म 28",
                "फॉर्म 26"));
        list.add(q(9014,
                "तुम्ही तुमचे नोंदणीकृत वाहन कायमचे दुसऱ्या राज्यात नेल्यास किती महिन्यांत पुन्हा नोंदणी करणे बंधनकारक आहे?",
                "12 महिन्यांच्या आत",
                "12 महिन्यांच्या आत",
                "3 महिन्यांच्या आत",
                "6 महिन्यांच्या आत"));
        list.add(q(9015,
                "कलम 194E नुसार रुग्णवाहिका किंवा अग्निशमन दलाला रस्ता न दिल्यास कोणता दंड होतो?",
                "₹10,000 दंड आणि/किंवा 6 महिने तुरुंगवास",
                "₹5,000 दंड आणि/किंवा 3 महिने तुरुंगवास",
                "₹2,000 दंड आणि 3 महिने परवाना तात्पुरता बंद",
                "₹10,000 दंड आणि/किंवा 6 महिने तुरुंगवास"));
        list.add(q(9016,
                "तुमची कार स्टॉप लाईन ओलांडून चौकात मध्यभागी पोहोचली असताना सिग्नल पिवळा झाल्यास काय करावे?",
                "न थांबता सावधगिरीने चौक पार करावा",
                "जागा असल्यास समोरच्या पांढऱ्या रेषेवर थांबावे",
                "चौकाच्या बॉक्समध्येच त्वरित ब्रेक दाबून थांबावे",
                "न थांबता सावधगिरीने चौक पार करावा"));
        list.add(q(9017,
                "रात्री दाट धुक्यात (Fog) गाडी चालवताना कोणती हेडलाईट सेटिंग सर्वात सुरक्षित आणि कायदेशीर असते?",
                "लो-बीम (Low Beam) आणि फॉग लॅम्प चालू ठेवावेत",
                "धुके चिरून पाहण्यासाठी हाय-बीम चालू ठेवावे",
                "लो-बीम (Low Beam) आणि फॉग लॅम्प चालू ठेवावेत",
                "पार्किंग आणि हॅझर्ड लाईट सुरू ठेवून गाडी चालवावी"));
        list.add(q(9018,
                "भारतामध्ये अनियंत्रित गोलाकार चौकात (Roundabout) प्रवेश करताना कोणत्या वाहनांना आधी मार्ग द्यावा?",
                "उजव्या बाजूने चौकात फिरणाऱ्या वाहनांना",
                "डाव्या बाजूने वेगाने येणाऱ्या वाहनांना",
                "उजव्या बाजूने चौकात फिरणाऱ्या वाहनांना",
                "आतून डावीकडे बाहेर पडण्याचा सिग्नल देणाऱ्यांना"));
        list.add(q(9019,
                "डोंगराच्या तीव्र उतारावरून खाली येताना न्यूट्रलऐवजी कमी गिअरमध्ये (Low Gear) गाडी का ठेवावी?",
                "लो गिअरमुळे सुरक्षित इंजिन ब्रेकिंग नियंत्रण मिळते",
                "न्यूट्रलमध्ये उतरताना ब्रेक अधिक थंड राहतात",
                "क्लच दाबून उतरल्याने स्टीअरिंग नियंत्रण सुधारते",
                "लो गिअरमुळे सुरक्षित इंजिन ब्रेकिंग नियंत्रण मिळते"));
        list.add(q(9020,
                "रात्री महामार्गावर समोरून येणारे वाहन वारंवार हाय-बीम फ्लॅश करत असल्यास त्याचा मुख्य अर्थ काय असतो?",
                "तुमचा प्रकाश डोळ्यावर येत आहे; बीम कमी करा",
                "पुढे पोलीस तपासणी किंवा अपघाताची सूचना देत आहेत",
                "तुमचा प्रकाश डोळ्यावर येत आहे; बीम कमी करा",
                "तुम्ही उजव्या लेनच्या कडेला राहावे अशी विनंती"));
        list.add(q(9021,
                "हॅझर्ड लाईट (दोन्ही इंडिकेटर) चालू ठेवून झेब्रा क्रॉसिंग किंवा बस स्टॉपजवळ 2 मिनिटे थांबता येते का?",
                "नाही, हॅझर्ड लाईट लावूनही तेथे थांबण्यास मनाई आहे",
                "होय, प्रवासी सोडण्यासाठी 2 मिनिटे परवानगी आहे",
                "नाही, हॅझर्ड लाईट लावूनही तेथे थांबण्यास मनाई आहे",
                "होय, ड्रायव्हर सीटवर कोणीतरी बसलेले असल्यास"));
        list.add(q(9022,
                "मुसळधार पावसात पुढे गाडी चालवताना हॅझर्ड लाईट (Double Indicator) चालू ठेवणे नियमांनुसार योग्य आहे का?",
                "नाही, हॅझर्ड लाईट फक्त बंद पडलेल्या उभ्या वाहनासाठी",
                "होय, लुकलुकणाऱ्या लाईटमुळे मागच्या वाहनांना इशारा मिळतो",
                "नाही, हॅझर्ड लाईट फक्त बंद पडलेल्या उभ्या वाहनासाठी",
                "होय, जेव्हा महामार्गावर वेग 40 km/h पेक्षा कमी होतो"));
        list.add(q(9023,
                "रस्ता पूर्ण रिकामा आहे आणि झेब्रा क्रॉसिंगवर कोणीही पादचारी नाही. तेथे ओव्हरटेक करण्याची परवानगी आहे का?",
                "नाही, झेब्रा क्रॉसिंगवर ओव्हरटेक करणे वर्ज्य आहे",
                "होय, जवळपास कोणीही पादचारी नसल्यास परवानगी आहे",
                "होय, फक्त हळू दुचाकी वाहनांसाठी परवानगी आहे",
                "नाही, झेब्रा क्रॉसिंगवर ओव्हरटेक करणे वर्ज्य आहे"));
        list.add(q(9024,
                "लाल सिग्नलवर 'Free Left' फलक किंवा हिरवा डावा बाण नसल्यास तुम्ही कायदेशीररीत्या डावीकडे वळू शकता का?",
                "नाही, हिरवा सिग्नल किंवा डाव्या बाणाची वाट पहा",
                "होय, भारतात डावे वळण नेहमीच मोकळे असते",
                "नाही, हिरवा सिग्नल किंवा डाव्या बाणाची वाट पहा",
                "होय, पूर्ण थांबल्यानंतर पुढचा रस्ता मोकळा असल्यास"));
        list.add(q(9025,
                "मोटार वाहन कायदा कलम 129 अंतर्गत दुचाकीवरून प्रवास करताना हेल्मेट घालण्यापासून कोणाला कायदेशीर सूट आहे?",
                "फेटा (पगडी) परिधान करणाऱ्या शीख दुचाकीस्वारांना",
                "30 km/h पेक्षा कमी वेगात मागे बसणाऱ्या प्रवाशाला",
                "फक्त निवासी कॉलनीच्या गल्लीत वाहन चालवणाऱ्यांना",
                "फेटा (पगडी) परिधान करणाऱ्या शीख दुचाकीस्वारांना"));
        list.add(q(9026,
                "तुमचा ड्रायव्हिंग लायसन्स काल संपला आणि कलम 15 नुसार नूतनीकरणासाठी 30 दिवसांची मुदत आहे. आज गाडी चालवता येईल का?",
                "नाही, मुदत संपल्यानंतर गाडी चालवणे बेकायदेशीर आहे",
                "होय, 30 दिवसांच्या ग्रेस काळात चालवणे कायदेशीर आहे",
                "नाही, मुदत संपल्यानंतर गाडी चालवणे बेकायदेशीर आहे",
                "होय, जर ऑनलाइन नूतनीकरण पावती सोबत असेल"));
        list.add(q(9027,
                "ओल्या निसरड्या रस्त्यावर कारची मागील चाके अचानक डावीकडे (LEFT) घसरल्यास नियंत्रण मिळवण्यासाठी स्टीअरिंग कुठे वळवावे?",
                "ॲक्सिलरेटर सोडून स्टीअरिंग हळुवार डावीकडे वळवावे",
                "घसरण थांबवण्यासाठी स्टीअरिंग हळुवार उजवीकडे वळवावे",
                "स्टीअरिंग सरळ धरून मजबुतीने ABS ब्रेक दाबावेत",
                "ॲक्सिलरेटर सोडून स्टीअरिंग हळुवार डावीकडे वळवावे"));
        list.add(q(9028,
                "मोटार वाहन कायदा कलम 43 नुसार नवीन वाहनाची तात्पुरती नोंदणी (Temporary Registration) साधारण किती काळ वैध असते?",
                "1 महिन्यासाठी वैध (मुदतवाढ नाही)",
                "खरेदी तारखेपासून 3 महिन्यांसाठी वैध",
                "1 महिन्यासाठी वैध (मुदतवाढ नाही)",
                "कायमचे RC मिळेपर्यंत 45 दिवस वैध"));
        list.add(q(9029,
                "नवीन खरेदी केलेल्या BS-VI खाजगी कारसाठी पहिले प्रदूषण नियंत्रण (PUC) प्रमाणपत्र कायदेशीररीत्या कधी काढावे लागते?",
                "पहिल्या नोंदणी तारखेपासून 1 वर्षानंतर",
                "पहिल्या नोंदणी तारखेपासून 6 महिन्यांनंतर",
                "पहिल्या नोंदणी तारखेपासून 1 वर्षानंतर",
                "पहिल्या नोंदणी तारखेपासून 2 वर्षांनंतर"));
        list.add(q(9030,
                "सुधारित कलम 184 नुसार वाहन चालवताना मोबाईल फोनचा कोणता वापर कायदेशीररीत्या अनुमत आहे?",
                "डॅशबोर्डवर बसवलेला फोन फक्त नेव्हिगेशनसाठी",
                "वायरलेस इअरबड्सद्वारे हँड्स-फ्री व्हॉईस कॉलिंग करणे",
                "लाल सिग्नलवर थांबून नकाशा किंवा संदेश तपासणे",
                "डॅशबोर्डवर बसवलेला फोन फक्त नेव्हिगेशनसाठी"));
        list.add(q(9031,
                "केंद्रीय मोटार वाहन नियमांनुसार (CMVR) मोटार वाहनांच्या टायरमध्ये किमान कायदेशीर ट्रेड खोली किती असणे आवश्यक आहे?",
                "किमान 1.6 mm",
                "किमान 1.0 mm",
                "किमान 1.6 mm",
                "किमान 2.5 mm"));
        list.add(q(9032,
                "भारतीय रस्त्यांवर बंद पडलेले वाहन टोइंग (Towing) करताना कमाल परवानगी असलेली वेग मर्यादा किती असते?",
                "25 km/h",
                "40 km/h",
                "25 km/h",
                "15 km/h"));
        list.add(q(9033,
                "मोटार वाहन कायदा कलम 50 नुसार एकाच राज्यांतर्गत वाहन मालकी हस्तांतरणाची माहिती किती दिवसांत देणे बंधनकारक आहे?",
                "हस्तांतरणाच्या 14 दिवसांच्या आत",
                "हस्तांतरणाच्या 30 दिवसांच्या आत",
                "हस्तांतरणाच्या 14 दिवसांच्या आत",
                "हस्तांतरणाच्या 45 दिवसांच्या आत"));
        list.add(q(9034,
                "सुधारित कलम 190(2) नुसार वैध PUC प्रमाणपत्राशिवाय वाहन चालवल्यास पहिल्या गुन्ह्यासाठी कमाल दंड किती आहे?",
                "₹10,000 पर्यंत दंड आणि/किंवा 3 महिने जेल",
                "₹2,000 पर्यंत दंड आणि/किंवा 1 महिना जेल",
                "₹10,000 पर्यंत दंड आणि/किंवा 3 महिने जेल",
                "₹5,000 दंड आणि 6 महिने परवाना निलंबन"));
        list.add(q(9035,
                "जुनी कार खरेदी करताना किंवा विकताना मालकी हस्तांतरणासाठी (Ownership Transfer) कोणते दोन RTO फॉर्म भरणे आवश्यक असते?",
                "फॉर्म 29 आणि फॉर्म 30",
                "फॉर्म 28 आणि फॉर्म 29",
                "फॉर्म 29 आणि फॉर्म 30",
                "फॉर्म 26 आणि फॉर्म 35"));
        list.add(q(9036,
                "कार कर्जाची पूर्ण परतफेड केल्यानंतर RC वरून बँकेचे हायपोथेकेशन (HP) काढण्यासाठी कोणता RTO फॉर्म सादर करावा लागतो?",
                "फॉर्म 35",
                "फॉर्म 34",
                "फॉर्म 35",
                "फॉर्म 32"));
        list.add(q(9037,
                "भारतात जारी केल्या जाणाऱ्या आंतरराष्ट्रीय ड्रायव्हिंग परमिटची (IDP) कमाल वैधता किती असते?",
                "1 वर्ष (किंवा DL संपेपर्यंत)",
                "3 वर्षे (किंवा DL संपेपर्यंत)",
                "1 वर्ष (किंवा DL संपेपर्यंत)",
                "जारी केल्यापासून 5 वर्षे"));
        list.add(q(9038,
                "कलम 134 नुसार जखमी अपघाताच्या वेळी पोलीस उपस्थित नसल्यास किती वेळात जवळच्या पोलीस ठाण्यात कळवणे आवश्यक आहे?",
                "24 तासांच्या आत",
                "48 तासांच्या आत",
                "24 तासांच्या आत",
                "12 तासांच्या आत"));
        list.add(q(9039,
                "दोन-लेन रस्त्यावर मध्यभागी एक तुटक पांढरी रेषा आणि शेजारी अखंड पिवळी रेषा असल्यास ओव्हरटेकसाठी कधी ओलांडता येते?",
                "फक्त तुमच्या बाजूला तुटक रेषा असेल तेव्हाच",
                "फक्त तुमच्या बाजूला अखंड रेषा असेल तेव्हाच",
                "फक्त तुमच्या बाजूला तुटक रेषा असेल तेव्हाच",
                "समोरील रस्ता 100 मीटरपर्यंत मोकळा असल्यास"));
        list.add(q(9040,
                "भारतात नवीन खरेदी केलेल्या खाजगी (Non-Transport) कारचे नोंदणी प्रमाणपत्र (RC) सुरुवातीला किती वर्षांसाठी वैध असते?",
                "पहिल्या नोंदणीपासून 15 वर्षे",
                "पहिल्या नोंदणीपासून 10 वर्षे",
                "पहिल्या नोंदणीपासून 15 वर्षे",
                "पहिल्या नोंदणीपासून 20 वर्षे"));
        return list;
    }

    private static List<Task_QueConstructor> getKannadaHardQuestions() {
        List<Task_QueConstructor> list = new ArrayList<>();
        list.add(q(9001,
                "ಮೋಟಾರು ವಾಹನ ಕಾಯ್ದೆ ಸೆಕ್ಷನ್ 185 ರ ಪ್ರಕಾರ, ಭಾರತದಲ್ಲಿ ವಾಹನ ಚಲಾಯಿಸುವಾಗ ರಕ್ತದಲ್ಲಿ ಮದ್ಯದ ಕಾನೂನು ಮಿತಿ ಎಷ್ಟು?",
                "100 ml ರಕ್ತದಲ್ಲಿ 30 mg ಆಲ್ಕೋಹಾಲ್",
                "100 ml ರಕ್ತದಲ್ಲಿ 50 mg ಆಲ್ಕೋಹಾಲ್",
                "100 ml ರಕ್ತದಲ್ಲಿ 30 mg ಆಲ್ಕೋಹಾಲ್",
                "100 ml ರಕ್ತದಲ್ಲಿ 20 mg ಆಲ್ಕೋಹಾಲ್"));
        list.add(q(9002,
                "ನಿಮ್ಮ ಕಾರಿನ ವೇಗ 40 km/h ನಿಂದ ದುಪ್ಪಟ್ಟಾಗಿ 80 km/h ಆದರೆ, ಬ್ರೇಕ್ ಹಾಕಿದ ನಂತರ ನಿಲ್ಲುವ ದೂರ ಎಷ್ಟು ಪಟ್ಟು ಹೆಚ್ಚಾಗುತ್ತದೆ?",
                "4 ಪಟ್ಟು ಹೆಚ್ಚಾಗುತ್ತದೆ",
                "2 ಪಟ್ಟು (ದುಪ್ಪಟ್ಟು) ಆಗುತ್ತದೆ",
                "3 ಪಟ್ಟು ಆಗುತ್ತದೆ",
                "4 ಪಟ್ಟು ಹೆಚ್ಚಾಗುತ್ತದೆ"));
        list.add(q(9003,
                "ತಿದ್ದುಪಡಿಯಾದ ಮೋಟಾರು ವಾಹನ ಕಾಯ್ದೆ (ಸೆಕ್ಷನ್ 185) ಪ್ರಕಾರ ಮೊದಲ ಬಾರಿ ಮದ್ಯಪಾನ ಮಾಡಿ ಚಾಲನೆ ಮಾಡಿದರೆ ಶಿಕ್ಷೆ ಏನು?",
                "₹10,000 ದಂಡ ಮತ್ತು/ಅಥವಾ 6 ತಿಂಗಳು ಜೈಲು",
                "₹5,000 ದಂಡ ಮತ್ತು 3 ತಿಂಗಳು ಜೈಲು",
                "₹10,000 ದಂಡ ಮತ್ತು/ಅಥವಾ 6 ತಿಂಗಳು ಜೈಲು",
                "₹2,000 ದಂಡ ಮತ್ತು 3 ತಿಂಗಳು ಅಮಾನತು"));
        list.add(q(9004,
                "ಟ್ರಾನ್ಸ್‌ಪೋರ್ಟ್ ವಾಹನದ ಲರ್ನರ್ ಲೈಸೆನ್ಸ್ ಪಡೆಯಲು ಕನಿಷ್ಠ ವಯಸ್ಸು ಮತ್ತು ಅನುಭವ ಎಷ್ಟು ಬೇಕು?",
                "20 ವರ್ಷ ಮತ್ತು 1 ವರ್ಷ LMV ಅನುಭವ",
                "20 ವರ್ಷ ಮತ್ತು 1 ವರ್ಷ LMV ಅನುಭವ",
                "18 ವರ್ಷ ಮತ್ತು 1 ವರ್ಷ LMV ಅನುಭವ",
                "21 ವರ್ಷ ಮತ್ತು 6 ತಿಂಗಳು LMV ಅನುಭವ"));
        list.add(q(9005,
                "ಲರ್ನರ್ ಲೈಸೆನ್ಸ್ ಎಷ್ಟು ಕಾಲ ಮಾನ್ಯವಾಗಿರುತ್ತದೆ ಮತ್ತು ಶಾಶ್ವತ ಪರೀಕ್ಷೆಗೆ ಕನಿಷ್ಠ ಎಷ್ಟು ದಿನಗಳ ನಂತರ ಅರ್ಜಿ ಸಲ್ಲಿಸಬಹುದು?",
                "6 ತಿಂಗಳು ಮಾನ್ಯ; 30 ದಿನಗಳ ನಂತರ ಪರೀಕ್ಷೆ",
                "1 ವರ್ಷ ಮಾನ್ಯ; 15 ದಿನಗಳ ನಂತರ ಪರೀಕ್ಷೆ",
                "6 ತಿಂಗಳು ಮಾನ್ಯ; 30 ದಿನಗಳ ನಂತರ ಪರೀಕ್ಷೆ",
                "3 ತಿಂಗಳು ಮಾನ್ಯ; 45 ದಿನಗಳ ನಂತರ ಪರೀಕ್ಷೆ"));
        list.add(q(9006,
                "ರಾತ್ರಿ ವೇಳೆ ಮಿನುಗುವ ಹಳದಿ (Flashing Amber) ಮತ್ತು ಮಿನುಗುವ ಕೆಂಪು (Flashing Red) ಸಿಗ್ನಲ್ ನಡುವಿನ ವ್ಯತ್ಯಾಸವೇನು?",
                "ಹಳದಿ: ನಿಧಾನಿಸಿ ಎಚ್ಚರ; ಕೆಂಪು: ಸಂಪೂರ್ಣ ನಿಲ್ಲಿಸಿ",
                "ಹಳದಿ: ಸಂಪೂರ್ಣ ನಿಲ್ಲಿಸಿ; ಕೆಂಪು: ಪ್ರವೇಶ ನಿಷೇಧ",
                "ಹಳದಿ: ಬಲಕ್ಕೆ ದಾರಿ ಬಿಡಿ; ಕೆಂಪು: ನಿಧಾನ ಸಾಗಿ",
                "ಹಳದಿ: ನಿಧಾನಿಸಿ ಎಚ್ಚರ; ಕೆಂಪು: ಸಂಪೂರ್ಣ ನಿಲ್ಲಿಸಿ"));
        list.add(q(9007,
                "ಸೆಕ್ಷನ್ 196 ರ ಪ್ರಕಾರ ಮಾನ್ಯ ವಿಮೆ (Insurance) ಇಲ್ಲದೆ ವಾಹನ ಚಲಾಯಿಸಿದರೆ ಮೊದಲ ಬಾರಿಗೆ ಶಿಕ್ಷೆ ಏನು?",
                "₹2,000 ದಂಡ ಮತ್ತು/ಅಥವಾ 3 ತಿಂಗಳು ಜೈಲು",
                "₹2,000 ದಂಡ ಮತ್ತು/ಅಥವಾ 3 ತಿಂಗಳು ಜೈಲು",
                "₹1,000 ದಂಡ ಮತ್ತು 1 ತಿಂಗಳು ಸಂಚಾರ ಸೇವೆ",
                "₹5,000 ದಂಡ ಮತ್ತು 6 ತಿಂಗಳು ಪರವಾನಗಿ ರದ್ದು"));
        list.add(q(9008,
                "ರಸ್ತೆಯ ಮಧ್ಯದಲ್ಲಿ ಎರಡು ನಿರಂತರ ಬಿಳಿ ಅಥವಾ ಹಳದಿ ಗೆರೆಗಳು (Double Solid Line) ಇದ್ದಾಗ ನಿಯಮವೇನು?",
                "ದಾಟುವುದು, ಓವರ್‌ಟೇಕ್, ಯು-ಟರ್ನ್ ನಿಷಿದ್ಧ",
                "ದಾಟುವುದು, ಓವರ್‌ಟೇಕ್, ಯು-ಟರ್ನ್ ನಿಷಿದ್ಧ",
                "ನಿಧಾನಗತಿಯ ದ್ವಿಚಕ್ರ ವಾಹನಗಳನ್ನು ಮಾತ್ರ ದಾಟಬಹುದು",
                "ಬಲಭಾಗದ ರಸ್ತೆಗೆ ತಿರುಗಲು ದಾಟಲು ಅನುಮತಿ ಇದೆ"));
        list.add(q(9009,
                "ಭಾರೀ ಮಳೆ ಅಥವಾ ಜಾರುವ ರಸ್ತೆಯಲ್ಲಿ ಮುಂದಿನ ವಾಹನದಿಂದ ಕನಿಷ್ಠ ಎಷ್ಟು ಸೆಕೆಂಡುಗಳ ಅಂತರ ಕಾಯ್ದುಕೊಳ್ಳಬೇಕು?",
                "ಕನಿಷ್ಠ 4 ರಿಂದ 6 ಸೆಕೆಂಡುಗಳ ಅಂತರ",
                "ಕನಿಷ್ಠ 2 ರಿಂದ 3 ಸೆಕೆಂಡುಗಳ ಅಂತರ",
                "ಕನಿಷ್ಠ 4 ರಿಂದ 6 ಸೆಕೆಂಡುಗಳ ಅಂತರ",
                "ಪ್ರತಿ 20 km/h ಗೆ 1 ಕಾರಿನ ಉದ್ದ"));
        list.add(q(9010,
                "ಸೆಕ್ಷನ್ 199A ಪ್ರಕಾರ ಅಪ್ರಾಪ್ತ ವಯಸ್ಕರು ವಾಹನ ಚಲಾಯಿಸಿ ಅಪರಾಧ ಎಸಗಿದರೆ ಮಾಲೀಕ/ಪೋಷಕರಿಗೆ ಏನು ಶಿಕ್ಷೆ?",
                "₹25,000 ದಂಡ, 3 ವರ್ಷ ಜೈಲು, 1 ವರ್ಷ RC ರದ್ದು",
                "₹10,000 ದಂಡ, 1 ವರ್ಷ ಜೈಲು, 6 ತಿಂಗಳು RC ರದ್ದು",
                "₹15,000 ದಂಡ ಮತ್ತು 1 ವರ್ಷ ಲೈಸೆನ್ಸ್ ರದ್ದು",
                "₹25,000 ದಂಡ, 3 ವರ್ಷ ಜೈಲು, 1 ವರ್ಷ RC ರದ್ದು"));
        list.add(q(9011,
                "ಭಾರತೀಯ ಸಂಚಾರ ನಿಯಮಗಳ ಪ್ರಕಾರ ಎಡಭಾಗದಿಂದ (Left Side) ಓವರ್‌ಟೇಕ್ ಮಾಡುವುದು ಯಾವಾಗ ಕಾನೂನುಬದ್ಧವಾಗಿದೆ?",
                "ಮುಂದಿನ ವಾಹನ ಬಲಕ್ಕೆ ತಿರುಗಲು ಮಧ್ಯಕ್ಕೆ ಸರಿದಾಗ",
                "ಯಾವುದೇ ಮಲ್ಟಿ-ಲೇನ್ ರಸ್ತೆಯಲ್ಲಿ ಅನುಮತಿ ಇಲ್ಲ",
                "ಮುಂದಿನ ವಾಹನ ಬಲಕ್ಕೆ ತಿರುಗಲು ಮಧ್ಯಕ್ಕೆ ಸರಿದಾಗ",
                "ಎಡಭಾಗದ ಲೇನ್ ಹೆಚ್ಚು ವೇಗವಾಗಿ ಚಲಿಸುತ್ತಿರುವಾಗ"));
        list.add(q(9012,
                "ಕಿರಿದಾದ ಬೆಟ್ಟದ ಇಳಿಜಾರಿನಲ್ಲಿ ಎರಡು ವಾಹನಗಳು ದಾಟಲು ಸಾಧ್ಯವಾಗದಿದ್ದಾಗ ಯಾರಿಗೆ ಮೊದಲ ಹಕ್ಕು ಇರುತ್ತದೆ?",
                "ಮೇಲಕ್ಕೆ ಹತ್ತುವ (Uphill) ವಾಹನಕ್ಕೆ ಹಕ್ಕು",
                "ಕೆಳಗೆ ಇಳಿಯುವ (Downhill) ವಾಹನಕ್ಕೆ ಹಕ್ಕು",
                "ಭಾರವಾದ ವಾಣಿಜ್ಯ ಟ್ರಕ್ ಅಥವಾ ಬಸ್‌ಗೆ ಹಕ್ಕು",
                "ಮೇಲಕ್ಕೆ ಹತ್ತುವ (Uphill) ವಾಹನಕ್ಕೆ ಹಕ್ಕು"));
        list.add(q(9013,
                "ವಾಹನವನ್ನು ಬೇರೆ ರಾಜ್ಯಕ್ಕೆ ವರ್ಗಾಯಿಸಲು NOC ಪಡೆಯಲು ಯಾವ RTO ಫಾರ್ಮ್ ಬೇಕು?",
                "ಫಾರ್ಮ್ 28",
                "ಫಾರ್ಮ್ 29",
                "ಫಾರ್ಮ್ 28",
                "ಫಾರ್ಮ್ 26"));
        list.add(q(9014,
                "ನಿಮ್ಮ ವಾಹನವನ್ನು ಶಾಶ್ವತವಾಗಿ ಬೇರೆ ರಾಜ್ಯಕ್ಕೆ ಕೊಂಡೊಯ್ದರೆ ಎಷ್ಟು ತಿಂಗಳೊಳಗೆ ಮರು-ನೋಂದಣಿ ಮಾಡಿಸಬೇಕು?",
                "12 ತಿಂಗಳ ಒಳಗೆ",
                "12 ತಿಂಗಳ ಒಳಗೆ",
                "3 ತಿಂಗಳ ಒಳಗೆ",
                "6 ತಿಂಗಳ ಒಳಗೆ"));
        list.add(q(9015,
                "ಸೆಕ್ಷನ್ 194E ಪ್ರಕಾರ ಆಂಬ್ಯುಲೆನ್ಸ್ ಅಥವಾ ಅಗ್ನಿಶಾಮಕ ವಾಹನಕ್ಕೆ ದಾರಿ ಬಿಡದಿದ್ದರೆ ಏನು ದಂಡ?",
                "₹10,000 ದಂಡ ಮತ್ತು/ಅಥವಾ 6 ತಿಂಗಳು ಜೈಲು",
                "₹5,000 ದಂಡ ಮತ್ತು/ಅಥವಾ 3 ತಿಂಗಳು ಜೈಲು",
                "₹2,000 ದಂಡ ಮತ್ತು 3 ತಿಂಗಳು ಲೈಸೆನ್ಸ್ ತಡೆ",
                "₹10,000 ದಂಡ ಮತ್ತು/ಅಥವಾ 6 ತಿಂಗಳು ಜೈಲು"));
        list.add(q(9016,
                "ನಿಮ್ಮ ಕಾರು ಈಗಾಗಲೇ ಸ್ಟಾಪ್ ಲೈನ್ ದಾಟಿ ಜಂಕ್ಷನ್ ಒಳಗೆ ಬಂದಿರುವಾಗ ಸಿಗ್ನಲ್ ಹಳದಿಯಾದರೆ ಏನು ಮಾಡಬೇಕು?",
                "ನಿಲ್ಲಿಸದೆ ಎಚ್ಚರಿಕೆಯಿಂದ ಜಂಕ್ಷನ್ ದಾಟಬೇಕು",
                "ಜಾಗವಿದ್ದರೆ ಎದುರು ಬಿಳಿ ಗೆರೆಯ ಬಳಿ ನಿಲ್ಲಬೇಕು",
                "ಬಾಕ್ಸ್ ಒಳಗೆಯೇ ತಕ್ಷಣ ಬ್ರೇಕ್ ಹಾಕಿ ನಿಲ್ಲಬೇಕು",
                "ನಿಲ್ಲಿಸದೆ ಎಚ್ಚರಿಕೆಯಿಂದ ಜಂಕ್ಷನ್ ದಾಟಬೇಕು"));
        list.add(q(9017,
                "ರಾತ್ರಿಯಲ್ಲಿ ದಟ್ಟ ಮಂಜಿನಲ್ಲಿ (Fog) ವಾಹನ ಚಲಾಯಿಸುವಾಗ ಯಾವ ಹೆಡ್‌ಲೈಟ್ ಸೆಟ್ಟಿಂಗ್ ಅತ್ಯಂತ ಸುರಕ್ಷಿತ ಮತ್ತು ಸರಿಯಾದದ್ದು?",
                "ಲೋ ಬೀಮ್ (Low Beam) ಜೊತೆಗೆ ಫಾಗ್ ಲ್ಯಾಂಪ್ ಆನ್ ಮಾಡಿ",
                "ದಟ್ಟ ಮಂಜನ್ನು ಭೇದಿಸಿ ನೋಡಲು ಹೈ ಬೀಮ್ ಆನ್ ಮಾಡಿ",
                "ಲೋ ಬೀಮ್ (Low Beam) ಜೊತೆಗೆ ಫಾಗ್ ಲ್ಯಾಂಪ್ ಆನ್ ಮಾಡಿ",
                "ಪಾರ್ಕಿಂಗ್ ಹಾಗೂ ಹಜಾರ್ಡ್ ಲೈಟ್ ಹಾಕಿ ಚಲಾಯಿಸಿ"));
        list.add(q(9018,
                "ಭಾರತದಲ್ಲಿ ರೌಂಡ್‌ಅಬೌಟ್ (ವೃತ್ತಾಕಾರದ ಜಂಕ್ಷನ್) ಪ್ರವೇಶಿಸುವಾಗ ಯಾವ ವಾಹನಗಳಿಗೆ ಮೊದಲು ದಾರಿ ಬಿಡಬೇಕು?",
                "ನಿಮ್ಮ ಬಲಭಾಗದಿಂದ ವೃತ್ತದಲ್ಲಿ ಬರುವ ವಾಹನಗಳಿಗೆ",
                "ನಿಮ್ಮ ಎಡಭಾಗದಿಂದ ವೇಗವಾಗಿ ಬರುವ ವಾಹನಗಳಿಗೆ",
                "ನಿಮ್ಮ ಬಲಭಾಗದಿಂದ ವೃತ್ತದಲ್ಲಿ ಬರುವ ವಾಹನಗಳಿಗೆ",
                "ಒಳಗಿನಿಂದ ಎಡಕ್ಕೆ ಹೊರಡುವ ಸಿಗ್ನಲ್ ನೀಡುವ ವಾಹನಗಳಿಗೆ"));
        list.add(q(9019,
                "ಬೆಟ್ಟದ ಇಳಿಜಾರಿನಲ್ಲಿ ಕೆಳಗೆ ಇಳಿಯುವಾಗ ನ್ಯೂಟ್ರಲ್ ಬದಲು ಕಡಿಮೆ ಗೇರ್‌ನಲ್ಲಿ (Low Gear) ವಾಹನ ಏಕೆ ಇರಿಸಬೇಕು?",
                "ಲೋ ಗೇರ್ ಸುರಕ್ಷಿತ ಎಂಜಿನ್ ಬ್ರೇಕಿಂಗ್ ನಿಯಂತ್ರಣ ನೀಡುತ್ತದೆ",
                "ನ್ಯೂಟ್ರಲ್‌ನಲ್ಲಿ ಇಳಿಯುವುದರಿಂದ ಬ್ರೇಕ್ ತಂಪಾಗಿರುತ್ತದೆ",
                "ಕ್ಲಚ್ ಒತ್ತಿ ಇಳಿಯುವುದರಿಂದ ಸ್ಟೀರಿಂಗ್ ಹಿಡಿತ ಸುಧಾರಿಸುತ್ತದೆ",
                "ಲೋ ಗೇರ್ ಸುರಕ್ಷಿತ ಎಂಜಿನ್ ಬ್ರೇಕಿಂಗ್ ನಿಯಂತ್ರಣ ನೀಡುತ್ತದೆ"));
        list.add(q(9020,
                "ರಾತ್ರಿ ಹೆದ್ದಾರಿಯಲ್ಲಿ ಎದುರು ಬರುವ ವಾಹನವು ಪದೇ ಪದೇ ಹೈ-ಬೀಮ್ ಫ್ಲ್ಯಾಶ್ ಮಾಡುತ್ತಿದ್ದರೆ ಅದರ ಮುಖ್ಯ ಅರ್ಥವೇನು?",
                "ನಿಮ್ಮ ಬೆಳಕು ಅವರ ಕಣ್ಣಿಗೆ ಬೀಳುತ್ತಿದೆ; ಬೀಮ್ ತಗ್ಗಿಸಿ",
                "ಮುಂದೆ ಪೊಲೀಸ್ ತಪಾಸಣೆ ಅಥವಾ ಅಪಘಾತದ ಎಚ್ಚರಿಕೆ",
                "ನಿಮ್ಮ ಬೆಳಕು ಅವರ ಕಣ್ಣಿಗೆ ಬೀಳುತ್ತಿದೆ; ಬೀಮ್ ತಗ್ಗಿಸಿ",
                "ಬಲ ಲೇನ್ ಅಂಚಿನಲ್ಲಿಯೇ ಸಾಗಲು ನಿಮಗೆ ವಿನಂತಿ"));
        list.add(q(9021,
                "ಹಜಾರ್ಡ್ ಲೈಟ್ ಆನ್ ಮಾಡಿ ಜೀಬ್ರಾ ಕ್ರಾಸಿಂಗ್ ಅಥವಾ ಬಸ್ ನಿಲ್ದಾಣದ ಬಳಿ 2 ನಿಮಿಷ ಕಾರ್ ನಿಲ್ಲಿಸಬಹುದೇ?",
                "ಇಲ್ಲ, ಹಜಾರ್ಡ್ ಲೈಟ್ ಹಾಕಿದ್ದರೂ ಅಲ್ಲಿ ನಿಲ್ಲಿಸುವುದು ನಿಷಿದ್ಧ",
                "ಹೌದು, ಪ್ರಯಾಣಿಕರನ್ನು ಇಳಿಸಲು 2 ನಿಮಿಷ ಅನುಮತಿ ಇದೆ",
                "ಇಲ್ಲ, ಹಜಾರ್ಡ್ ಲೈಟ್ ಹಾಕಿದ್ದರೂ ಅಲ್ಲಿ ನಿಲ್ಲಿಸುವುದು ನಿಷಿದ್ಧ",
                "ಹೌದು, ಚಾಲಕನ ಸೀಟಿನಲ್ಲಿ ಯಾರಾದರೂ ಕುಳಿತಿದ್ದರೆ"));
        list.add(q(9022,
                "ಭಾರೀ ಮಳೆಯಲ್ಲಿ ಮುಂದಕ್ಕೆ ಚಲಿಸುವಾಗ ಕಾರಿನ ಹಜಾರ್ಡ್ ಲೈಟ್ (Double Indicator) ಆನ್ ಮಾಡುವುದು ನಿಯಮದ ಪ್ರಕಾರ ಸರಿಯೇ?",
                "ಇಲ್ಲ, ಹಜಾರ್ಡ್ ಲೈಟ್ ಕೇವಲ ನಿಂತ ಕೆಟ್ಟ ವಾಹನಕ್ಕೆ ಮಾತ್ರ",
                "ಹೌದು, ಮಿನುಗುವ ದೀಪಗಳು ಹಿಂದಿನ ವಾಹನಗಳಿಗೆ ಎಚ್ಚರಿಕೆ ನೀಡುತ್ತವೆ",
                "ಇಲ್ಲ, ಹಜಾರ್ಡ್ ಲೈಟ್ ಕೇವಲ ನಿಂತ ಕೆಟ್ಟ ವಾಹನಕ್ಕೆ ಮಾತ್ರ",
                "ಹೌದು, ಹೆದ್ದಾರಿಯಲ್ಲಿ ವೇಗ 40 km/h ಗಿಂತ ಕಡಿಮೆ ಇದ್ದಾಗ"));
        list.add(q(9023,
                "ರಸ್ತೆ ಸಂಪೂರ್ಣ ಖಾಲಿ ಇದ್ದು ಜೀಬ್ರಾ ಕ್ರಾಸಿಂಗ್‌ನಲ್ಲಿ ಯಾರೂ ಪಾದಚಾರಿ ಇಲ್ಲದಿದ್ದಾಗ ಅಲ್ಲಿ ಓವರ್‌ಟೇಕ್ ಮಾಡಬಹುದೇ?",
                "ಇಲ್ಲ, ಜೀಬ್ರಾ ಕ್ರಾಸಿಂಗ್ ಮೇಲೆ ಓವರ್‌ಟೇಕ್ ನಿಷೇಧಿಸಲಾಗಿದೆ",
                "ಹೌದು, ಹತ್ತಿರದಲ್ಲಿ ಪಾದಚಾರಿ ಇಲ್ಲದಿದ್ದರೆ ಅನುಮತಿ ಇದೆ",
                "ಹೌದು, ನಿಧಾನಗತಿಯ ದ್ವಿಚಕ್ರ ವಾಹನಗಳಿಗೆ ಮಾತ್ರ ಅನುಮತಿ ಇದೆ",
                "ಇಲ್ಲ, ಜೀಬ್ರಾ ಕ್ರಾಸಿಂಗ್ ಮೇಲೆ ಓವರ್‌ಟೇಕ್ ನಿಷೇಧಿಸಲಾಗಿದೆ"));
        list.add(q(9024,
                "ಕೆಂಪು ಸಿಗ್ನಲ್‌ನಲ್ಲಿ 'Free Left' ಬೋರ್ಡ್ ಅಥವಾ ಹಸಿರು ಎಡ ಬಾಣ ಇಲ್ಲದಿದ್ದರೆ ನೀವು ಕಾನೂನುಬದ್ಧವಾಗಿ ಎಡಕ್ಕೆ ತಿರುಗಬಹುದೇ?",
                "ಇಲ್ಲ, ಹಸಿರು ಸಿಗ್ನಲ್ ಅಥವಾ ಎಡ ಬಾಣಕ್ಕೆ ಕಾಯಬೇಕು",
                "ಹೌದು, ಭಾರತದಲ್ಲಿ ಎಡಕ್ಕೆ ತಿರುಗುವುದು ಯಾವಾಗಲೂ ಉಚಿತ",
                "ಇಲ್ಲ, ಹಸಿರು ಸಿಗ್ನಲ್ ಅಥವಾ ಎಡ ಬಾಣಕ್ಕೆ ಕಾಯಬೇಕು",
                "ಹೌದು, ಪೂರ್ಣ ನಿಲ್ಲಿಸಿ ರಸ್ತೆ ಖಾಲಿ ಇದ್ದರೆ ತಿರುಗಬಹುದು"));
        list.add(q(9025,
                "ಮೋಟಾರು ವಾಹನ ಕಾಯ್ದೆ ಸೆಕ್ಷನ್ 129 ರ ಅಡಿಯಲ್ಲಿ ದ್ವಿಚಕ್ರ ವಾಹನದಲ್ಲಿ ಹೆಲ್ಮೆಟ್ ಧರಿಸುವುದರಿಂದ ಯಾರಿಗೆ ಕಾನೂನು ವಿನಾಯಿತಿ ಇದೆ?",
                "ಪೇಟ (ಟರ್ಬನ್) ಧರಿಸುವ ಸಿಖ್ ದ್ವಿಚಕ್ರ ಸವಾರರಿಗೆ",
                "30 km/h ಗಿಂತ ಕಡಿಮೆ ವೇಗದಲ್ಲಿ ಹಿಂಬದಿ ಸವಾರರಿಗೆ",
                "ವಸತಿ ಬೀದಿ ರಸ್ತೆಗಳಲ್ಲಿ ಮಾತ್ರ ಓಡಿಸುವ ಸವಾರರಿಗೆ",
                "ಪೇಟ (ಟರ್ಬನ್) ಧರಿಸುವ ಸಿಖ್ ದ್ವಿಚಕ್ರ ಸವಾರರಿಗೆ"));
        list.add(q(9026,
                "ನಿಮ್ಮ ಡ್ರೈವಿಂಗ್ ಲೈಸೆನ್ಸ್ ನಿನ್ನೆ ಮುಕ್ತಾಯವಾಗಿದೆ ಮತ್ತು ಸೆಕ್ಷನ್ 15 ರಲ್ಲಿ 30 ದಿನಗಳ ನವೀಕರಣ ಅವಧಿ ಇದೆ. ಇಂದು ಚಾಲನೆ ಮಾಡಬಹುದೇ?",
                "ಇಲ್ಲ, ಅವಧಿ ಮುಗಿದ ದಿನಾಂಕದ ನಂತರ ಚಾಲನೆ ಅಕ್ರಮ",
                "ಹೌದು, 30 ದಿನಗಳ ಗ್ರೇಸ್ ಅವಧಿಯಲ್ಲಿ ಕಾನೂನುಬದ್ಧವಾಗಿದೆ",
                "ಇಲ್ಲ, ಅವಧಿ ಮುಗಿದ ದಿನಾಂಕದ ನಂತರ ಚಾಲನೆ ಅಕ್ರಮ",
                "ಹೌದು, ಆನ್‌ಲೈನ್ ನವೀಕರಣ ರಸೀದಿ ಜೊತೆಗಿದ್ದರೆ"));
        list.add(q(9027,
                "ಒದ್ದೆಯಾದ ರಸ್ತೆಯಲ್ಲಿ ಕಾರಿನ ಹಿಂಬದಿ ಚಕ್ರಗಳು ಎಡಕ್ಕೆ (LEFT) ಜಾರಿದರೆ ನಿಯಂತ್ರಣ ಪಡೆಯಲು ಸ್ಟೀರಿಂಗ್ ಹೇಗೆ ತಿರುಗಿಸಬೇಕು?",
                "ಆಕ್ಸಿಲರೇಟರ್ ಬಿಟ್ಟು ಸ್ಟೀರಿಂಗ್ ನಿಧಾನವಾಗಿ ಎಡಕ್ಕೆ ತಿರುಗಿಸಿ",
                "ಜಾರುವಿಕೆಯನ್ನು ತಡೆಯಲು ಸ್ಟೀರಿಂಗ್ ನಿಧಾನವಾಗಿ ಬಲಕ್ಕೆ ತಿರುಗಿಸಿ",
                "ಸ್ಟೀರಿಂಗ್ ನೇರವಾಗಿ ಹಿಡಿದು ಬಲವಾಗಿ ABS ಬ್ರೇಕ್ ಒತ್ತಿ",
                "ಆಕ್ಸಿಲರೇಟರ್ ಬಿಟ್ಟು ಸ್ಟೀರಿಂಗ್ ನಿಧಾನವಾಗಿ ಎಡಕ್ಕೆ ತಿರುಗಿಸಿ"));
        list.add(q(9028,
                "ಮೋಟಾರು ವಾಹನ ಕಾಯ್ದೆ ಸೆಕ್ಷನ್ 43 ರ ಪ್ರಕಾರ ಹೊಸ ವಾಹನದ ತಾತ್ಕಾಲಿಕ ನೋಂದಣಿ (TR) ಸಾಮಾನ್ಯವಾಗಿ ಎಷ್ಟು ಕಾಲ ಮಾನ್ಯವಾಗಿರುತ್ತದೆ?",
                "1 ತಿಂಗಳು ಮಾನ್ಯ (ನವೀಕರಿಸಲಾಗುವುದಿಲ್ಲ)",
                "ಖರೀದಿ ದಿನಾಂಕದಿಂದ 3 ತಿಂಗಳು ಮಾನ್ಯ",
                "1 ತಿಂಗಳು ಮಾನ್ಯ (ನವೀಕರಿಸಲಾಗುವುದಿಲ್ಲ)",
                "ಶಾಶ್ವತ RC ಬರುವವರೆಗೆ 45 ದಿನಗಳು ಮಾನ್ಯ"));
        list.add(q(9029,
                "ಹೊಸ BS-VI ಖಾಸಗಿ ಕಾರಿಗೆ ಮೊದಲ ಬಾರಿಗೆ ಮಾಲಿನ್ಯ ನಿಯಂತ್ರಣ (PUC) ಪ್ರಮಾಣಪತ್ರ ಕಾನೂನುಬದ್ಧವಾಗಿ ಯಾವಾಗ ಅಗತ್ಯವಿರುತ್ತದೆ?",
                "ಮೊದಲ ನೋಂದಣಿ ದಿನಾಂಕದಿಂದ 1 ವರ್ಷದ ನಂತರ",
                "ಮೊದಲ ನೋಂದಣಿ ದಿನಾಂಕದಿಂದ 6 ತಿಂಗಳ ನಂತರ",
                "ಮೊದಲ ನೋಂದಣಿ ದಿನಾಂಕದಿಂದ 1 ವರ್ಷದ ನಂತರ",
                "ಮೊದಲ ನೋಂದಣಿ ದಿನಾಂಕದಿಂದ 2 ವರ್ಷಗಳ ನಂತರ"));
        list.add(q(9030,
                "ತಿದ್ದುಪಡಿಯಾದ ಸೆಕ್ಷನ್ 184 ರ ಪ್ರಕಾರ ಚಾಲನೆ ಮಾಡುವಾಗ ಮೊಬೈಲ್ ಫೋನ್‌ನ ಯಾವ ಬಳಕೆಗೆ ಕಾನೂನು ಅನುಮತಿ ಇದೆ?",
                "ಡ್ಯಾಶ್‌ಬೋರ್ಡ್‌ನಲ್ಲಿ ಜೋಡಿಸಿದ ಫೋನ್ ನ್ಯಾವಿಗೇಷನ್‌ಗೆ ಮಾತ್ರ",
                "ವೈರ್‌ಲೆಸ್ ಇಯರ್‌ಬಡ್ಸ್ ಮೂಲಕ ಹ್ಯಾಂಡ್ಸ್-ಫ್ರೀ ಧ್ವನಿ ಕರೆಗಳು",
                "ಕೆಂಪು ಸಿಗ್ನಲ್‌ನಲ್ಲಿ ನಿಂತಾಗ ನಕ್ಷೆ ಅಥವಾ ಸಂದೇಶ ಓದುವುದು",
                "ಡ್ಯಾಶ್‌ಬೋರ್ಡ್‌ನಲ್ಲಿ ಜೋಡಿಸಿದ ಫೋನ್ ನ್ಯಾವಿಗೇಷನ್‌ಗೆ ಮಾತ್ರ"));
        list.add(q(9031,
                "ಕೇಂದ್ರ ಮೋಟಾರು ವಾಹನ ನಿಯಮಗಳ (CMVR) ಪ್ರಕಾರ ವಾಹನದ ಟೈರ್‌ಗಳಲ್ಲಿ ಕನಿಷ್ಠ ಕಾನೂನುಬದ್ಧ ಟ್ರೆಡ್ ಆಳ ಎಷ್ಟಿರಬೇಕು?",
                "ಕನಿಷ್ಠ 1.6 mm",
                "ಕನಿಷ್ಠ 1.0 mm",
                "ಕನಿಷ್ಠ 1.6 mm",
                "ಕನಿಷ್ಠ 2.5 mm"));
        list.add(q(9032,
                "ಭಾರತೀಯ ರಸ್ತೆಗಳಲ್ಲಿ ಕೆಟ್ಟುನಿಂತ ವಾಹನವನ್ನು ಟೋಯಿಂಗ್ (Towing) ಮಾಡುವಾಗ ಅನುಮತಿಸಲಾದ ಗರಿಷ್ಠ ವೇಗ ಮಿತಿ ಎಷ್ಟು?",
                "25 km/h",
                "40 km/h",
                "25 km/h",
                "15 km/h"));
        list.add(q(9033,
                "ಸೆಕ್ಷನ್ 50 ರ ಪ್ರಕಾರ ಒಂದೇ ರಾಜ್ಯದೊಳಗೆ ವಾಹನ ಮಾಲೀಕತ್ವ ವರ್ಗಾವಣೆಯನ್ನು ಎಷ್ಟು ದಿನಗಳ ಒಳಗೆ ವರದಿ ಮಾಡಬೇಕು?",
                "ವರ್ಗಾವಣೆಯಾದ 14 ದಿನಗಳ ಒಳಗೆ",
                "ವರ್ಗಾವಣೆಯಾದ 30 ದಿನಗಳ ಒಳಗೆ",
                "ವರ್ಗಾವಣೆಯಾದ 14 ದಿನಗಳ ಒಳಗೆ",
                "ವರ್ಗಾವಣೆಯಾದ 45 ದಿನಗಳ ಒಳಗೆ"));
        list.add(q(9034,
                "ತಿದ್ದುಪಡಿಯಾದ ಸೆಕ್ಷನ್ 190(2) ಪ್ರಕಾರ ಮಾನ್ಯ PUC ಪ್ರಮಾಣಪತ್ರ ಇಲ್ಲದೆ ಚಾಲನೆ ಮಾಡಿದರೆ ಮೊದಲ ಬಾರಿ ಗರಿಷ್ಠ ದಂಡ ಎಷ್ಟು?",
                "₹10,000 ವರೆಗೆ ದಂಡ ಮತ್ತು/ಅಥವಾ 3 ತಿಂಗಳು ಜೈಲು",
                "₹2,000 ವರೆಗೆ ದಂಡ ಮತ್ತು/ಅಥವಾ 1 ತಿಂಗಳು ಜೈಲು",
                "₹10,000 ವರೆಗೆ ದಂಡ ಮತ್ತು/ಅಥವಾ 3 ತಿಂಗಳು ಜೈಲು",
                "₹5,000 ದಂಡ ಮತ್ತು 6 ತಿಂಗಳು ಲೈಸೆನ್ಸ್ ಅಮಾನತು"));
        list.add(q(9035,
                "ಬಳಸಿದ ಕಾರನ್ನು ಖರೀದಿಸುವಾಗ ಅಥವಾ ಮಾರಾಟ ಮಾಡುವಾಗ ಮಾಲೀಕತ್ವ ವರ್ಗಾವಣೆಗೆ ಯಾವ ಎರಡು RTO ಫಾರ್ಮ್‌ಗಳು ಕಡ್ಡಾಯ?",
                "ಫಾರ್ಮ್ 29 ಮತ್ತು ಫಾರ್ಮ್ 30",
                "ಫಾರ್ಮ್ 28 ಮತ್ತು ಫಾರ್ಮ್ 29",
                "ಫಾರ್ಮ್ 29 ಮತ್ತು ಫಾರ್ಮ್ 30",
                "ಫಾರ್ಮ್ 26 ಮತ್ತು ಫಾರ್ಮ್ 35"));
        list.add(q(9036,
                "ಕಾರು ಸಾಲವನ್ನು ಸಂಪೂರ್ಣವಾಗಿ ತೀರಿಸಿದ ನಂತರ RC ಯಿಂದ ಬ್ಯಾಂಕ್ ಹೈಪೋಥೆಕೇಶನ್ (HP) ತೆಗೆದುಹಾಕಲು ಯಾವ RTO ಫಾರ್ಮ್ ಬೇಕು?",
                "ಫಾರ್ಮ್ 35",
                "ಫಾರ್ಮ್ 34",
                "ಫಾರ್ಮ್ 35",
                "ಫಾರ್ಮ್ 32"));
        list.add(q(9037,
                "ಭಾರತದಲ್ಲಿ ನೀಡಲಾಗುವ ಅಂತರರಾಷ್ಟ್ರೀಯ ಡ್ರೈವಿಂಗ್ ಪರ್ಮಿಟ್ (IDP) ಗರಿಷ್ಠ ಎಷ್ಟು ಕಾಲ ಮಾನ್ಯವಾಗಿರುತ್ತದೆ?",
                "1 ವರ್ಷ (ಅಥವಾ DL ಮುಗಿಯುವವರೆಗೆ)",
                "3 ವರ್ಷ (ಅಥವಾ DL ಮುಗಿಯುವವರೆಗೆ)",
                "1 ವರ್ಷ (ಅಥವಾ DL ಮುಗಿಯುವವರೆಗೆ)",
                "ನೀಡಿದ ದಿನಾಂಕದಿಂದ 5 ವರ್ಷಗಳವರೆಗೆ"));
        list.add(q(9038,
                "ಸೆಕ್ಷನ್ 134 ರ ಪ್ರಕಾರ ಗಾಯಗೊಂಡ ಅಪಘಾತದ ಸ್ಥಳದಲ್ಲಿ ಪೊಲೀಸರು ಇಲ್ಲದಿದ್ದರೆ ಎಷ್ಟು ಗಂಟೆಗಳಲ್ಲಿ ಹತ್ತಿರದ ಠಾಣೆಗೆ ವರದಿ ಮಾಡಬೇಕು?",
                "24 ಗಂಟೆಗಳ ಒಳಗೆ",
                "48 ಗಂಟೆಗಳ ಒಳಗೆ",
                "24 ಗಂಟೆಗಳ ಒಳಗೆ",
                "12 ಗಂಟೆಗಳ ಒಳಗೆ"));
        list.add(q(9039,
                "ಎರಡು-ಲೇನ್ ರಸ್ತೆಯ ಮಧ್ಯದಲ್ಲಿ ಒಂದು ತುಂಡಾದ ಬಿಳಿ ಗೆರೆ ಮತ್ತು ಪಕ್ಕದಲ್ಲಿ ನಿರಂತರ ಹಳದಿ ಗೆರೆ ಇದ್ದರೆ ಓವರ್‌ಟೇಕ್‌ಗೆ ಯಾವಾಗ ದಾಟಬಹುದು?",
                "ನಿಮ್ಮ ಬದಿಯಲ್ಲಿ ತುಂಡಾದ ಗೆರೆ ಇದ್ದಾಗ ಮಾತ್ರ",
                "ನಿಮ್ಮ ಬದಿಯಲ್ಲಿ ನಿರಂತರ ಗೆರೆ ಇದ್ದಾಗ ಮಾತ್ರ",
                "ನಿಮ್ಮ ಬದಿಯಲ್ಲಿ ತುಂಡಾದ ಗೆರೆ ಇದ್ದಾಗ ಮಾತ್ರ",
                "ಎದುರು ರಸ್ತೆ 100 ಮೀಟರ್ ವರೆಗೆ ಖಾಲಿ ಇದ್ದಾಗ"));
        list.add(q(9040,
                "ಭಾರತದಲ್ಲಿ ಹೊಸ ಖಾಸಗಿ (Non-Transport) ಕಾರಿನ ನೋಂದಣಿ ಪ್ರಮಾಣಪತ್ರ (RC) ಆರಂಭದಲ್ಲಿ ಎಷ್ಟು ವರ್ಷಗಳವರೆಗೆ ಮಾನ್ಯವಾಗಿರುತ್ತದೆ?",
                "ಮೊದಲ ನೋಂದಣಿಯಿಂದ 15 ವರ್ಷಗಳು",
                "ಮೊದಲ ನೋಂದಣಿಯಿಂದ 10 ವರ್ಷಗಳು",
                "ಮೊದಲ ನೋಂದಣಿಯಿಂದ 15 ವರ್ಷಗಳು",
                "ಮೊದಲ ನೋಂದಣಿಯಿಂದ 20 ವರ್ಷಗಳು"));
        return list;
    }

    private static List<Task_QueConstructor> getTeluguHardQuestions() {
        List<Task_QueConstructor> list = new ArrayList<>();
        list.add(q(9001,
                "మోటారు వాహన చట్టం సెక్షన్ 185 ప్రకారం, భారతదేశంలో డ్రైవింగ్ చేసేటప్పుడు రక్తంలో అనుమతించబడిన ఆల్కహాల్ పరిమితి ఎంత?",
                "100 ml రక్తంలో 30 mg ఆల్కహాల్",
                "100 ml రక్తంలో 50 mg ఆల్కహాల్",
                "100 ml రక్తంలో 30 mg ఆల్కహాల్",
                "100 ml రక్తంలో 20 mg ఆల్కహాల్"));
        list.add(q(9002,
                "మీ కారు వేగం 40 km/h నుండి రెట్టింపై 80 km/h అయితే, బ్రేక్ వేసిన తర్వాత ఆగే దూరం ఎన్ని రెట్లు పెరుగుతుంది?",
                "4 రెట్లు పెరుగుతుంది",
                "2 రెట్లు (రెట్టింపు) అవుతుంది",
                "3 రెట్లు అవుతుంది",
                "4 రెట్లు పెరుగుతుంది"));
        list.add(q(9003,
                "సవరించిన మోటారు వాహన చట్టం (సెక్షన్ 185) ప్రకారం మొదటిసారి మద్యం తాగి వాహనం నడిపితే ఎంత శిక్ష ఉంటుంది?",
                "₹10,000 జరిమానా మరియు/లేదా 6 నెలల జైలు",
                "₹5,000 జరిమానా మరియు 3 నెలల జైలు",
                "₹10,000 జరిమానా మరియు/లేదా 6 నెలల జైలు",
                "₹2,000 జరిమానా మరియు 3 నెలల సస్పెన్షన్"));
        list.add(q(9004,
                "ట్రాన్స్‌పోర్ట్ వాహనం యొక్క లెర్నర్ లైసెన్స్ పొందడానికి కనీస వయస్సు మరియు అనుభవం ఎంత ఉండాలి?",
                "20 సంవత్సరాలు మరియు 1 ఏడాది LMV అనుభవం",
                "20 సంవత్సరాలు మరియు 1 ఏడాది LMV అనుభవం",
                "18 సంవత్సరాలు మరియు 1 ఏడాది LMV అనుభవం",
                "21 సంవత్సరాలు మరియు 6 నెలల LMV అనుభవం"));
        list.add(q(9005,
                "లెర్నర్ లైసెన్స్ ఎంతకాలం చెల్లుతుంది మరియు శాశ్వత లైసెన్స్ పరీక్షకు కనీసం ఎన్ని రోజుల తర్వాత దరఖాస్తు చేయవచ్చు?",
                "6 నెలలు చెల్లుతుంది; 30 రోజుల తర్వాత పరీక్ష",
                "1 సంవత్సరం చెల్లుతుంది; 15 రోజుల తర్వాత పరీక్ష",
                "6 నెలలు చెల్లుతుంది; 30 రోజుల తర్వాత పరీక్ష",
                "3 నెలలు చెల్లుతుంది; 45 రోజుల తర్వాత పరీక్ష"));
        list.add(q(9006,
                "రాత్రిపూట మినుకుమినుకుమనే పసుపు (Flashing Amber) మరియు ఎరుపు (Flashing Red) సిగ్నల్స్ మధ్య తేడా ఏమిటి?",
                "పసుపు: నెమ్మది జాగ్రత్త; ఎరుపు: పూర్తిగా ఆగి వెళ్ళండి",
                "పసుపు: పూర్తిగా ఆగాలి; ఎరుపు: ప్రవేశం నిషేధం",
                "పసుపు: కుడివైపు దారి; ఎరుపు: నెమ్మది వెళ్ళండి",
                "పసుపు: నెమ్మది జాగ్రత్త; ఎరుపు: పూర్తిగా ఆగి వెళ్ళండి"));
        list.add(q(9007,
                "సెక్షన్ 196 ప్రకారం చెల్లుబాటు అయ్యే బీమా (Insurance) లేకుండా వాహనం నడిపితే మొదటిసారి శిక్ష ఏమిటి?",
                "₹2,000 జరిమానా మరియు/లేదా 3 నెలల జైలు",
                "₹2,000 జరిమానా మరియు/లేదా 3 నెలల జైలు",
                "₹1,000 జరిమానా మరియు 1 నెల ట్రాఫిక్ సేవ",
                "₹5,000 జరిమానా మరియు 6 నెలల లైసెన్స్ రద్దు"));
        list.add(q(9008,
                "రోడ్డు మధ్యలో రెండు అవిచ్ఛిన్న తెలుపు లేదా పసుపు గీతలు (Double Solid Line) ఉంటే నియమం ఏమిటి?",
                "గీత దాటడం, ఓవర్‌టేక్, యూ-టర్న్ నిషేధం",
                "గీత దాటడం, ఓవర్‌టేక్, యూ-టర్న్ నిషేధం",
                "నెమ్మది ద్విచక్ర వాహనాలను మాత్రమే దాటవచ్చు",
                "కుడివైపు వీధిలోకి తిరగడానికి దాటవచ్చు"));
        list.add(q(9009,
                "భారీ వర్షం లేదా జారుడు రోడ్డుపై ముందు వాహనం నుండి కనీసం ఎన్ని సెకన్ల దూరం పాటించాలి?",
                "కనీసం 4 నుండి 6 సెకన్ల దూరం",
                "కనీసం 2 నుండి 3 సెకన్ల దూరం",
                "కనీసం 4 నుండి 6 సెకన్ల దూరం",
                "ప్రతి 20 km/h కు 1 కారు పొడవు"));
        list.add(q(9010,
                "సెక్షన్ 199A ప్రకారం మైనర్ వాహనం నడిపి నేరం చేస్తే వాహన యజమాని/తల్లిదండ్రులకు ఏమి శిక్ష ఉంటుంది?",
                "₹25,000 జరిమానా, 3 ఏళ్ల జైలు, 1 ఏడాది RC రద్దు",
                "₹10,000 జరిమానా, 1 ఏడాది జైలు, 6 నెలల RC రద్దు",
                "₹15,000 జరిమానా మరియు 1 ఏడాది లైసెన్స్ రద్దు",
                "₹25,000 జరిమానా, 3 ఏళ్ల జైలు, 1 ఏడాది RC రద్దు"));
        list.add(q(9011,
                "భారతీయ ట్రాఫిక్ నియమాల ప్రకారం ఎడమవైపు (Left Side) నుండి ఓవర్‌టేక్ చేయడం ఎప్పుడు చట్టబద్ధం?",
                "ముందు వాహనం కుడివైపు తిరగడానికి మధ్యకు జరిగినప్పుడు",
                "ఏ మల్టీ-లేన్ రోడ్డులోనూ ఎప్పుడూ అనుమతి లేదు",
                "ముందు వాహనం కుడివైపు తిరగడానికి మధ్యకు జరిగినప్పుడు",
                "ఎడమవైపు లేన్ వేగంగా ముందుకు వెళుతున్నప్పుడు"));
        list.add(q(9012,
                "ఇరుకైన కొండ వాలుపై రెండు వాహనాలు పక్కపక్కనే వెళ్ళలేనప్పుడు ఎవరికి ముందు వెళ్ళే హక్కు ఉంటుంది?",
                "పైకి ఎక్కుతున్న (Uphill) వాహనానికి హక్కు",
                "కిందకు దిగే (Downhill) వాహనానికి హక్కు",
                "బరువైన వాణిజ్య ట్రక్ లేదా బస్సుకు హక్కు",
                "పైకి ఎక్కుతున్న (Uphill) వాహనానికి హక్కు"));
        list.add(q(9013,
                "వాహనాన్ని మరొక రాష్ట్రానికి బదిలీ చేయడానికి NOC పొందాలంటే ఏ RTO ఫారమ్ ఉపయోగించాలి?",
                "ఫారమ్ 28",
                "ఫారమ్ 29",
                "ఫారమ్ 28",
                "ఫారమ్ 26"));
        list.add(q(9014,
                "మీ వాహనాన్ని శాశ్వతంగా మరొక రాష్ట్రానికి తీసుకువెళితే ఎన్ని నెలల్లోపు రీ-రిజిస్ట్రేషన్ చేయించుకోవాలి?",
                "12 నెలలలోపు",
                "12 నెలలలోపు",
                "3 నెలలలోపు",
                "6 నెలలలోపు"));
        list.add(q(9015,
                "సెక్షన్ 194E ప్రకారం అంబులెన్స్ లేదా ఫైర్ ఇంజిన్‌కు దారి ఇవ్వకపోతే ఎంత జరిమానా పడుతుంది?",
                "₹10,000 జరిమానా మరియు/లేదా 6 నెలల జైలు",
                "₹5,000 జరిమానా మరియు/లేదా 3 నెలల జైలు",
                "₹2,000 జరిమానా మరియు 3 నెలల లైసెన్స్ నిలిపివేత",
                "₹10,000 జరిమానా మరియు/లేదా 6 నెలల జైలు"));
        list.add(q(9016,
                "మీ కారు ఇప్పటికే స్టాప్ లైన్ దాటి జంక్షన్ లోపలికి వెళ్ళినప్పుడు సిగ్నల్ పసుపు రంగులోకి మారితే ఏమి చేయాలి?",
                "ఆగకుండా జాగ్రత్తగా జంక్షన్ దాటాలి",
                "వీలైతే అవతలి తెలుపు గీత దగ్గర ఆగిపోవాలి",
                "బాక్స్ లోపలే వెంటనే బ్రేక్ వేసి ఆగిపోవాలి",
                "ఆగకుండా జాగ్రత్తగా జంక్షన్ దాటాలి"));
        list.add(q(9017,
                "రాత్రిపూట దట్టమైన పొగమంచు (Fog) లో డ్రైవింగ్ చేసేటప్పుడు ఏ హెడ్‌లైట్ సెట్టింగ్ అత్యంత సురక్షితమైనది?",
                "లో బీమ్ (Low Beam) తో పాటు ఫాగ్ ల్యాంప్స్ ఆన్ చేయండి",
                "దట్టమైన పొగమంచులో హై బీమ్ (High Beam) వేయండి",
                "లో బీమ్ (Low Beam) తో పాటు ఫాగ్ ల్యాంప్స్ ఆన్ చేయండి",
                "పార్కింగ్ మరియు హజార్డ్ లైట్లు మాత్రమే వేసి నడపండి"));
        list.add(q(9018,
                "భారతదేశంలో రౌండ్‌అబౌట్ (వృత్తాకార కూడలి) లోకి ప్రవేశించేటప్పుడు మీరు ఏ వాహనాలకు దారి ఇవ్వాలి?",
                "మీ కుడివైపు నుండి వృత్తంలో తిరుగుతున్న వాహనాలకు",
                "మీ ఎడమవైపు నుండి వేగంగా వస్తున్న వాహనాలకు",
                "మీ కుడివైపు నుండి వృత్తంలో తిరుగుతున్న వాహనాలకు",
                "లోపలి నుండి ఎడమవైపు బయటకు వెళ్ళే వాహనాలకు"));
        list.add(q(9019,
                "నిటారైన కొండ వాలుపై కిందికి దిగేటప్పుడు న్యూట్రల్‌కు బదులుగా లో గేర్‌ను (Low Gear) ఎందుకు ఉంచాలి?",
                "లో గేర్ సురక్షితమైన ఇంజిన్ బ్రేకింగ్ నియంత్రణ ఇస్తుంది",
                "న్యూట్రల్‌లో దిగడం వల్ల బ్రేక్‌లు చల్లగా ఉంటాయి",
                "క్లచ్ నొక్కి దిగడం వల్ల స్టీరింగ్ పట్టు బాగుంటుంది",
                "లో గేర్ సురక్షితమైన ఇంజిన్ బ్రేకింగ్ నియంత్రణ ఇస్తుంది"));
        list.add(q(9020,
                "రాత్రి హైవేపై ఎదురుగా వస్తున్న వాహనం పదే పదే హై-బీమ్ ఫ్లాష్ చేస్తే దాని ప్రధాన అర్థం ఏమిటి?",
                "మీ లైట్ వారి కళ్ళలో పడుతోంది; బీమ్ తగ్గించండి",
                "ముందు పోలీసు తనిఖీ లేదా ప్రమాదం ఉందని హెచ్చరిక",
                "మీ లైట్ వారి కళ్ళలో పడుతోంది; బీమ్ తగ్గించండి",
                "కుడి లేన్ అంచున ఉండమని మిమ్మల్ని కోరుతున్నారు"));
        list.add(q(9021,
                "హజార్డ్ లైట్లు ఆన్ చేసి జీబ్రా క్రాసింగ్ లేదా బస్ స్టాప్ దగ్గర 2 నిమిషాలు కారును ఆపవచ్చా?",
                "లేదు, హజార్డ్ లైట్లు వేసినా అక్కడ ఆగడం నిషేధం",
                "అవును, ప్రయాణికులను దింపడానికి 2 నిమిషాలు అనుమతి ఉంది",
                "లేదు, హజార్డ్ లైట్లు వేసినా అక్కడ ఆగడం నిషేధం",
                "అవును, డ్రైవర్ సీటులో ఎవరైనా కూర్చుని ఉంటే"));
        list.add(q(9022,
                "భారీ వర్షంలో ముందుకు డ్రైవింగ్ చేస్తున్నప్పుడు హజార్డ్ లైట్లు (Double Indicator) ఆన్ చేయడం నియమమా?",
                "కాదు, హజార్డ్ లైట్లు కేవలం ఆగి ఉన్న చెడిపోయిన వాహనానికే",
                "అవును, మినుకుమినుకుమనే లైట్లు వెనుక వాహనాలను హెచ్చరిస్తాయి",
                "కాదు, హజార్డ్ లైట్లు కేవలం ఆగి ఉన్న చెడిపోయిన వాహనానికే",
                "అవును, హైవేపై వేగం 40 km/h కంటే తక్కువగా ఉన్నప్పుడు"));
        list.add(q(9023,
                "రోడ్డు పూర్తిగా ఖాళీగా ఉండి జీబ్రా క్రాసింగ్‌పై ఎవరూ లేనప్పుడు అక్కడ ఓవర్‌టేక్ చేయవచ్చా?",
                "లేదు, జీబ్రా క్రాసింగ్‌పై ఓవర్‌టేక్ చేయడం నిషేధం",
                "అవును, దగ్గరలో పాదచారులు లేకపోతే అనుమతి ఉంది",
                "అవును, నెమ్మది ద్విచక్ర వాహనాలకు మాత్రమే అనుమతి ఉంది",
                "లేదు, జీబ్రా క్రాసింగ్‌పై ఓవర్‌టేక్ చేయడం నిషేధం"));
        list.add(q(9024,
                "ఎరుపు సిగ్నల్ వద్ద 'Free Left' బోర్డు లేదా ఆకుపచ్చ ఎడమ బాణం లేకపోతే మీరు చట్టబద్ధంగా ఎడమవైపు తిరగవచ్చా?",
                "లేదు, ఆకుపచ్చ లైట్ లేదా ఎడమ బాణం కోసం వేచి ఉండాలి",
                "అవును, భారతదేశంలో ఎడమ మలుపు ఎప్పుడూ ఫ్రీగా ఉంటుంది",
                "లేదు, ఆకుపచ్చ లైట్ లేదా ఎడమ బాణం కోసం వేచి ఉండాలి",
                "అవును, పూర్తిగా ఆగిన తర్వాత రోడ్డు ఖాళీగా ఉంటే"));
        list.add(q(9025,
                "మోటారు వాహన చట్టం సెక్షన్ 129 కింద ద్విచక్ర వాహనంపై హెల్మెట్ ధరించడం నుండి ఎవరికి చట్టపరమైన మినహాయింపు ఉంది?",
                "తలపాగా (టర్బన్) ధరించే సిక్కు ద్విచక్ర సవారీలకు",
                "30 km/h కంటే తక్కువ వేగంతో వెనుక కూర్చున్నవారికి",
                "నివాస వీధి రోడ్లలో మాత్రమే నడిపే వారికి",
                "తలపాగా (టర్బన్) ధరించే సిక్కు ద్విచక్ర సవారీలకు"));
        list.add(q(9026,
                "మీ డ్రైవింగ్ లైసెన్స్ నిన్నటితో గడువు ముగిసింది, సెక్షన్ 15 లో 30 రోజుల రెన్యువల్ గ్రేస్ ఉంది. ఈరోజు నడపవచ్చా?",
                "లేదు, గడువు ముగిసిన తర్వాత నడపడం చట్టవిరుద్ధం",
                "అవును, 30 రోజుల గ్రేస్ వ్యవధిలో నడపడం చట్టబద్ధం",
                "లేదు, గడువు ముగిసిన తర్వాత నడపడం చట్టవిరుద్ధం",
                "అవును, ఆన్‌లైన్ రెన్యువల్ రసీదు మీ దగ్గర ఉంటే"));
        list.add(q(9027,
                "తడి రోడ్డుపై కారు వెనుక చక్రాలు అకస్మాత్తుగా ఎడమవైపుకు (LEFT) జారితే నియంత్రణ కోసం స్టీరింగ్ ఎటు తిప్పాలి?",
                "యాక్సిలరేటర్ వదిలి స్టీరింగ్ నెమ్మదిగా ఎడమకు తిప్పండి",
                "జారడాన్ని ఆపడానికి స్టీరింగ్ నెమ్మదిగా కుడివైపు తిప్పండి",
                "స్టీరింగ్ నిటారుగా ఉంచి గట్టిగా ABS బ్రేక్ వేయండి",
                "యాక్సిలరేటర్ వదిలి స్టీరింగ్ నెమ్మదిగా ఎడమకు తిప్పండి"));
        list.add(q(9028,
                "మోటారు వాహన చట్టం సెక్షన్ 43 ప్రకారం కొత్త వాహనం యొక్క తాత్కాలిక రిజిస్ట్రేషన్ (TR) సాధారణంగా ఎంతకాలం చెల్లుతుంది?",
                "1 నెల పాటు చెల్లుతుంది (పునరుద్ధరించబడదు)",
                "కొనుగోలు తేదీ నుండి 3 నెలల పాటు చెల్లుతుంది",
                "1 నెల పాటు చెల్లుతుంది (పునరుద్ధరించబడదు)",
                "శాశ్వత RC వచ్చేవరకు 45 రోజులు చెల్లుతుంది"));
        list.add(q(9029,
                "కొత్తగా కొన్న BS-VI ప్రైవేట్ కారుకు మొదటిసారి కాలుష్య నియంత్రణ (PUC) సర్టిఫికెట్ చట్టబద్ధంగా ఎప్పుడు తీసుకోవాలి?",
                "మొదటి రిజిస్ట్రేషన్ తేదీ నుండి 1 సంవత్సరం తర్వాత",
                "మొదటి రిజిస్ట్రేషన్ తేదీ నుండి 6 నెలల తర్వాత",
                "మొదటి రిజిస్ట్రేషన్ తేదీ నుండి 1 సంవత్సరం తర్వాత",
                "మొదటి రిజిస్ట్రేషన్ తేదీ నుండి 2 సంవత్సరాల తర్వాత"));
        list.add(q(9030,
                "సవరించిన సెక్షన్ 184 ప్రకారం డ్రైవింగ్ చేస్తున్నప్పుడు మొబైల్ ఫోన్ యొక్క ఏ వినియోగానికి చట్టపరమైన అనుమతి ఉంది?",
                "డ్యాష్‌బోర్డ్‌పై పెట్టిన ఫోన్ నావిగేషన్ కోసం మాత్రమే",
                "వైర్‌లెస్ ఇయర్‌బడ్స్ ద్వారా హ్యాండ్స్-ఫ్రీ వాయిస్ కాల్స్",
                "ఎరుపు సిగ్నల్ వద్ద ఆగినప్పుడు మ్యాప్ లేదా మెసేజ్ చదవడం",
                "డ్యాష్‌బోర్డ్‌పై పెట్టిన ఫోన్ నావిగేషన్ కోసం మాత్రమే"));
        list.add(q(9031,
                "సెంట్రల్ మోటార్ వెహికల్స్ రూల్స్ (CMVR) ప్రకారం మోటారు వాహన టైర్లలో కనీస చట్టబద్ధ ట్రెడ్ లోతు ఎంత ఉండాలి?",
                "కనీసం 1.6 mm",
                "కనీసం 1.0 mm",
                "కనీసం 1.6 mm",
                "కనీసం 2.5 mm"));
        list.add(q(9032,
                "భారతీయ రోడ్లపై చెడిపోయిన వాహనాన్ని టోయింగ్ (Towing) చేసేటప్పుడు అనుమతించబడిన గరిష్ట వేగ పరిమితి ఎంత?",
                "25 km/h",
                "40 km/h",
                "25 km/h",
                "15 km/h"));
        list.add(q(9033,
                "సెక్షన్ 50 ప్రకారం ఒకే రాష్ట్రంలో వాహన యాజమాన్య బదిలీని ఎన్ని రోజుల్లోపు RTO కి తెలియజేయాలి?",
                "బదిలీ అయిన 14 రోజులలోపు",
                "బదిలీ అయిన 30 రోజులలోపు",
                "బదిలీ అయిన 14 రోజులలోపు",
                "బదిలీ అయిన 45 రోజులలోపు"));
        list.add(q(9034,
                "సవరించిన సెక్షన్ 190(2) ప్రకారం చెల్లుబాటు అయ్యే PUC లేకుండా నడిపితే మొదటిసారి గరిష్ట జరిమానా ఎంత?",
                "₹10,000 వరకు జరిమానా మరియు/లేదా 3 నెలల జైలు",
                "₹2,000 వరకు జరిమానా మరియు/లేదా 1 నెల జైలు",
                "₹10,000 వరకు జరిమానా మరియు/లేదా 3 నెలల జైలు",
                "₹5,000 జరిమానా మరియు 6 నెలల లైసెన్స్ సస్పెన్షన్"));
        list.add(q(9035,
                "పాత కారు కొనుగోలు లేదా అమ్మకం సమయంలో యాజమాన్య బదిలీ కోసం ఏ రెండు RTO ఫారమ్‌లు సమర్పించాలి?",
                "ఫారమ్ 29 మరియు ఫారమ్ 30",
                "ఫారమ్ 28 మరియు ఫారమ్ 29",
                "ఫారమ్ 29 మరియు ఫారమ్ 30",
                "ఫారమ్ 26 మరియు ఫారమ్ 35"));
        list.add(q(9036,
                "కారు లోన్ పూర్తిగా చెల్లించిన తర్వాత RC నుండి బ్యాంక్ హైపోథెకేషన్ (HP) తొలగించడానికి ఏ RTO ఫారమ్ సమర్పించాలి?",
                "ఫారమ్ 35",
                "ఫారమ్ 34",
                "ఫారమ్ 35",
                "ఫారమ్ 32"));
        list.add(q(9037,
                "భారతదేశంలో జారీ చేయబడిన అంతర్జాతీయ డ్రైవింగ్ పర్మిట్ (IDP) గరిష్ట చెల్లుబాటు కాలం ఎంత?",
                "1 సంవత్సరం (లేదా DL ముగిసే వరకు)",
                "3 సంవత్సరాలు (లేదా DL ముగిసే వరకు)",
                "1 సంవత్సరం (లేదా DL ముగిసే వరకు)",
                "జారీ తేదీ నుండి 5 సంవత్సరాలు"));
        list.add(q(9038,
                "సెక్షన్ 134 ప్రకారం గాయపడిన ప్రమాద స్థలంలో పోలీసులు లేకపోతే ఎంత సమయంలోగా సమీప పోలీస్ స్టేషన్‌కు సమాచారం ఇవ్వాలి?",
                "24 గంటలలోపు",
                "48 గంటలలోపు",
                "24 గంటలలోపు",
                "12 గంటలలోపు"));
        list.add(q(9039,
                "రెండు-లేన్ రోడ్డులో ఒక విరిగిన తెలుపు గీత మరియు దాని పక్కన నిరంతర పసుపు గీత ఉంటే ఓవర్‌టేక్ కోసం ఎప్పుడు దాటవచ్చు?",
                "మీ వైపు విరిగిన గీత ఉన్నప్పుడు మాత్రమే",
                "మీ వైపు నిరంతర గీత ఉన్నప్పుడు మాత్రమే",
                "మీ వైపు విరిగిన గీత ఉన్నప్పుడు మాత్రమే",
                "ఎదురు రోడ్డు 100 మీటర్ల వరకు ఖాళీగా ఉన్నప్పుడు"));
        list.add(q(9040,
                "భారతదేశంలో కొత్తగా కొన్న ప్రైవేట్ (Non-Transport) కారు రిజిస్ట్రేషన్ సర్టిఫికెట్ (RC) ప్రారంభంలో ఎన్ని ఏళ్ళు చెల్లుతుంది?",
                "మొదటి రిజిస్ట్రేషన్ నుండి 15 సంవత్సరాలు",
                "మొదటి రిజిస్ట్రేషన్ నుండి 10 సంవత్సరాలు",
                "మొదటి రిజిస్ట్రేషన్ నుండి 15 సంవత్సరాలు",
                "మొదటి రిజిస్ట్రేషన్ నుండి 20 సంవత్సరాలు"));
        return list;
    }

    private static List<Task_QueConstructor> getTamilHardQuestions() {
        List<Task_QueConstructor> list = new ArrayList<>();
        list.add(q(9001,
                "மோட்டார் வாகனச் சட்டம் பிரிவு 185-ன் கீழ், இந்தியாவில் வாகனம் ஓட்டும்போது இரத்தத்தில் அனுமதிக்கப்பட்ட ஆல்கஹால் அளவு என்ன?",
                "100 ml இரத்தத்தில் 30 mg ஆல்கஹால்",
                "100 ml இரத்தத்தில் 50 mg ஆல்கஹால்",
                "100 ml இரத்தத்தில் 30 mg ஆல்கஹால்",
                "100 ml இரத்தத்தில் 20 mg ஆல்கஹால்"));
        list.add(q(9002,
                "உங்கள் காரின் வேகம் 40 km/h-லிருந்து இருமடங்காக 80 km/h ஆனால், பிரேக் போட்ட பிறகு நிற்கும் தூரம் எத்தனை மடங்கு அதிகரிக்கும்?",
                "4 மடங்கு அதிகரிக்கும்",
                "2 மடங்கு (இருமடங்கு) ஆகும்",
                "3 மடங்கு ஆகும்",
                "4 மடங்கு அதிகரிக்கும்"));
        list.add(q(9003,
                "திருத்தப்பட்ட மோட்டார் வாகனச் சட்டத்தின்படி (பிரிவு 185) முதல்முறை மது அருந்தி வாகனம் ஓட்டினால் தண்டனை என்ன?",
                "₹10,000 அபராதம் மற்றும்/அல்லது 6 மாத சிறை",
                "₹5,000 அபராதம் மற்றும் 3 மாத சிறை",
                "₹10,000 அபராதம் மற்றும்/அல்லது 6 மாத சிறை",
                "₹2,000 அபராதம் மற்றும் 3 மாத இடைநீக்கம்"));
        list.add(q(9004,
                "போக்குவரத்து (Transport) வாகன பழகுநர் உரிமம் பெற குறைந்தபட்ச வயது மற்றும் அனுபவம் எவ்வளவு தேவை?",
                "20 வயது மற்றும் 1 வருட LMV அனுபவம்",
                "20 வயது மற்றும் 1 வருட LMV அனுபவம்",
                "18 வயது மற்றும் 1 வருட LMV அனுபவம்",
                "21 வயது மற்றும் 6 மாத LMV அனுபவம்"));
        list.add(q(9005,
                "பழகுநர் உரிமம் (LLR) எவ்வளவு காலம் செல்லுபடியாகும், நிரந்தர உரிமத் தேர்வுக்கு குறைந்தது எத்தனை நாட்கள் கழித்து விண்ணப்பிக்கலாம்?",
                "6 மாதங்கள் செல்லும்; 30 நாட்களில் தேர்வு",
                "1 வருடம் செல்லும்; 15 நாட்களில் தேர்வு",
                "6 மாதங்கள் செல்லும்; 30 நாட்களில் தேர்வு",
                "3 மாதங்கள் செல்லும்; 45 நாட்களில் தேர்வு"));
        list.add(q(9006,
                "இரவில் விட்டு விட்டு எரியும் மஞ்சள் (Flashing Amber) மற்றும் சிவப்பு (Flashing Red) சிக்னல்களுக்கு இடையே உள்ள வேறுபாடு என்ன?",
                "மஞ்சள்: மெதுவாக கவனம்; சிவப்பு: நின்று செல்",
                "மஞ்சள்: முழுமையாக நில்; சிவப்பு: நுழையத் தடை",
                "மஞ்சள்: வலதுபுறம் வழிவிடு; சிவப்பு: மெதுவாகச் செல்",
                "மஞ்சள்: மெதுவாக கவனம்; சிவப்பு: நின்று செல்"));
        list.add(q(9007,
                "பிரிவு 196-ன் கீழ் செல்லுபடியாகும் காப்பீடு (Insurance) இன்றி வாகனம் ஓட்டினால் முதல்முறை தண்டனை என்ன?",
                "₹2,000 அபராதம் மற்றும்/அல்லது 3 மாத சிறை",
                "₹2,000 அபராதம் மற்றும்/அல்லது 3 மாத சிறை",
                "₹1,000 அபராதம் மற்றும் 1 மாத போக்குவரத்து சேவை",
                "₹5,000 அபராதம் மற்றும் 6 மாத உரிமம் ரத்து"));
        list.add(q(9008,
                "சாலையின் நடுவில் இரண்டு தொடர்ச்சியான வெள்ளை அல்லது மஞ்சள் கோடுகள் (Double Solid Line) இருந்தால் விதி என்ன?",
                "கடத்தல், முந்துதல், யூ-டர்ன் எடுக்கத் தடை",
                "கடத்தல், முந்துதல், யூ-டர்ன் எடுக்கத் தடை",
                "மெதுவான இருசக்கர வாகனங்களை மட்டும் முந்தலாம்",
                "வலதுபுறத் தெருவில் திரும்பக் கோட்டைக் கடக்கலாம்"));
        list.add(q(9009,
                "கனமழை அல்லது வழுக்கும் சாலையில் முன்னால் செல்லும் வாகனத்திலிருந்து குறைந்தது எத்தனை வினாடிகள் இடைவெளி விட வேண்டும்?",
                "குறைந்தது 4 முதல் 6 வினாடிகள் இடைவெளி",
                "குறைந்தது 2 முதல் 3 வினாடிகள் இடைவெளி",
                "குறைந்தது 4 முதல் 6 வினாடிகள் இடைவெளி",
                "ஒவ்வொரு 20 km/h-க்கும் 1 கார் நீளம்"));
        list.add(q(9010,
                "பிரிவு 199A-ன் கீழ் 18 வயதுக்குட்பட்டவர் வாகனம் ஓட்டி குற்றம் செய்தால் வாகன உரிமையாளர்/பெற்றோருக்கு என்ன தண்டனை?",
                "₹25,000 அபராதம், 3 வருட சிறை, 1 வருட RC ரத்து",
                "₹10,000 அபராதம், 1 வருட சிறை, 6 மாத RC ரத்து",
                "₹15,000 அபராதம் மற்றும் 1 வருட உரிமம் ரத்து",
                "₹25,000 அபராதம், 3 வருட சிறை, 1 வருட RC ரத்து"));
        list.add(q(9011,
                "இந்திய போக்குவரத்து விதிகளின்படி இடதுபுறம் (Left Side) வழியாக முந்திச் செல்வது எப்போது சட்டப்பூர்வமானது?",
                "முன்னால் வாகனம் வலது திரும்ப நடுவில் நகர்ந்தால்",
                "எந்தப் பலவழிச் சாலையிலும் அனுமதி இல்லை",
                "முன்னால் வாகனம் வலது திரும்ப நடுவில் நகர்ந்தால்",
                "இடதுபுறத் தடம் அதிக வேகத்தில் செல்லும்போது"));
        list.add(q(9012,
                "குறுகலான மலைப் பாதையில் இரண்டு வாகனங்கள் ஒரே நேரத்தில் கடக்க முடியாதபோது யாருக்கு முன்னுரிமை உண்டு?",
                "மேலே ஏறும் (Uphill) வாகனத்திற்கு முன்னுரிமை",
                "கீழே இறங்கும் (Downhill) வாகனத்திற்கு முன்னுரிமை",
                "கனரக சரக்கு லாரி அல்லது பேருந்துக்கு முன்னுரிமை",
                "மேலே ஏறும் (Uphill) வாகனத்திற்கு முன்னுரிமை"));
        list.add(q(9013,
                "வாகனத்தை வேறு மாநிலத்திற்கு மாற்ற NOC பெற எந்த RTO படிவம் தேவை?",
                "படிவம் 28",
                "படிவம் 29",
                "படிவம் 28",
                "படிவம் 26"));
        list.add(q(9014,
                "உங்கள் வாகனத்தை நிரந்தரமாக வேறு மாநிலத்திற்கு கொண்டு சென்றால் எத்தனை மாதங்களுக்குள் மறு-பதிவு செய்ய வேண்டும்?",
                "12 மாதங்களுக்குள்",
                "12 மாதங்களுக்குள்",
                "3 மாதங்களுக்குள்",
                "6 மாதங்களுக்குள்"));
        list.add(q(9015,
                "பிரிவு 194E-ன் கீழ் ஆம்புலன்ஸ் அல்லது தீயணைப்பு வாகனத்திற்கு வழி விடாவிட்டால் என்ன தண்டனை?",
                "₹10,000 அபராதம் மற்றும்/அல்லது 6 மாத சிறை",
                "₹5,000 அபராதம் மற்றும்/அல்லது 3 மாத சிறை",
                "₹2,000 அபராதம் மற்றும் 3 மாத உரிமம் நிறுத்தம்",
                "₹10,000 அபராதம் மற்றும்/அல்லது 6 மாத சிறை"));
        list.add(q(9016,
                "உங்கள் கார் ஸ்டாப் கோட்டைக் கடந்து சந்திப்பிற்குள் வந்தபோது சிக்னல் மஞ்சளாக மாறினால் என்ன செய்ய வேண்டும்?",
                "நிற்காமல் கவனமாகச் சந்திப்பைக் கடக்க வேண்டும்",
                "இடம் இருந்தால் எதிரே உள்ள வெள்ளைக் கோட்டில் நில்லுங்கள்",
                "சந்திப்புப் பெட்டிக்குள்ளேயே உடனே பிரேக் போட்டு நில்லுங்கள்",
                "நிற்காமல் கவனமாகச் சந்திப்பைக் கடக்க வேண்டும்"));
        list.add(q(9017,
                "இரவில் அடர்ந்த பனிமூட்டத்தில் (Fog) வாகனம் ஓட்டும்போது எந்த ஹெட்லைட் அமைப்பு மிகவும் பாதுகாப்பானது?",
                "லோ பீம் (Low Beam) உடன் பனி விளக்கை ஆன் செய்யவும்",
                "அடர்ந்த பனியைப் பிளக்க ஹை பீம் (High Beam) ஆன் செய்யவும்",
                "லோ பீம் (Low Beam) உடன் பனி விளக்கை ஆன் செய்யவும்",
                "பார்க்கிங் மற்றும் ஹசார்ட் விளக்குகள் மட்டும் போட்டு ஓட்டவும்"));
        list.add(q(9018,
                "இந்தியாவில் ரவுண்டானா (வட்டச் சந்திப்பு) நுழையும்போது எந்த வாகனங்களுக்கு முதலில் வழி விட வேண்டும்?",
                "வலதுபுறமிருந்து வட்டத்தில் சுற்றி வரும் வாகனங்களுக்கு",
                "இடதுபுறமிருந்து வேகமாக வரும் வாகனங்களுக்கு",
                "வலதுபுறமிருந்து வட்டத்தில் சுற்றி வரும் வாகனங்களுக்கு",
                "உள்ளிருந்து இடதுபுறம் வெளியேற சிக்னல் காட்டும் வாகனங்களுக்கு"));
        list.add(q(9019,
                "செங்குத்தான மலைச் சரிவில் கீழே இறங்கும்போது நியூட்ரலுக்குப் பதிலாக குறைந்த கியரில் (Low Gear) ஏன் ஓட்ட வேண்டும்?",
                "குறைந்த கியர் பாதுகாப்பான எஞ்சின் பிரேக் கட்டுப்பாடு தரும்",
                "நியூட்ரலில் இறங்கும்போது பிரேக் குளிர்ச்சியாக இருக்கும்",
                "கிளட்ச் பிடித்து இறங்கினால் ஸ்டீயரிங் பிடிப்பு மேம்படும்",
                "குறைந்த கியர் பாதுகாப்பான எஞ்சின் பிரேக் கட்டுப்பாடு தரும்"));
        list.add(q(9020,
                "இரவு நெடுஞ்சாலையில் எதிரே வரும் வாகனம் மீண்டும் மீண்டும் ஹை-பீம் ஃபிளாஷ் செய்தால் அதன் முக்கியப் பொருள் என்ன?",
                "உங்கள் விளக்கு அவர்கள் கண்களைக் கூசுகிறது; டிம் செய்யவும்",
                "முன்னால் போலீஸ் சோதனை அல்லது விபத்து எச்சரிக்கை தருகிறார்கள்",
                "உங்கள் விளக்கு அவர்கள் கண்களைக் கூசுகிறது; டிம் செய்யவும்",
                "வலது பாதை ஓரத்திலேயே செல்லுமாறு கேட்டுக்கொள்கிறார்கள்"));
        list.add(q(9021,
                "ஹசார்ட் விளக்குகளை ஆன் செய்து ஜீப்ரா கிராசிங் அல்லது பேருந்து நிறுத்தம் அருகே 2 நிமிடம் நிறுத்தலாமா?",
                "இல்லை, ஹசார்ட் விளக்கு போட்டாலும் அங்கு நிறுத்தத் தடை",
                "ஆம், பயணிகளை இறக்கிவிட 2 நிமிடம் அனுமதி உண்டு",
                "இல்லை, ஹசார்ட் விளக்கு போட்டாலும் அங்கு நிறுத்தத் தடை",
                "ஆம், ஓட்டுநர் இருக்கையில் ஒருவர் அமர்ந்திருந்தால்"));
        list.add(q(9022,
                "கனமழையில் முன்னால் வாகனம் ஓட்டும்போது ஹசார்ட் விளக்குகளை (Double Indicator) ஆன் செய்வது சரியா?",
                "இல்லை, ஹசார்ட் விளக்குகள் நின்ற பழுதான வாகனத்திற்கு மட்டும்",
                "ஆம், விட்டு விட்டு எரியும் விளக்கு பின் வாகனங்களை எச்சரிக்கும்",
                "இல்லை, ஹசார்ட் விளக்குகள் நின்ற பழுதான வாகனத்திற்கு மட்டும்",
                "ஆம், நெடுஞ்சாலையில் வேகம் 40 km/h-க்குக் கீழ் இருந்தால்"));
        list.add(q(9023,
                "சாலை முற்றிலும் காலியாக இருந்து ஜீப்ரா கிராசிங்கில் பாதசாரிகள் யாரும் இல்லாவிட்டால் அங்கு முந்தலாமா?",
                "இல்லை, ஜீப்ரா கிராசிங்கில் முந்திச் செல்வது தடைசெய்யப்பட்டது",
                "ஆம், அருகில் பாதசாரிகள் யாரும் இல்லாவிட்டால் அனுமதி உண்டு",
                "ஆம், மெதுவான இருசக்கர வாகனங்களுக்கு மட்டும் அனுமதி உண்டு",
                "இல்லை, ஜீப்ரா கிராசிங்கில் முந்திச் செல்வது தடைசெய்யப்பட்டது"));
        list.add(q(9024,
                "சிவப்பு சிக்னலில் 'Free Left' பலகை அல்லது பச்சை இடது அம்புக்குறி இல்லாதபோது சட்டப்படி இடதுபுறம் திரும்பலாமா?",
                "இல்லை, பச்சை சிக்னல் அல்லது இடது அம்புக்குறிக்கு காத்திருக்கவும்",
                "ஆம், இந்தியாவில் இடதுபுறம் திரும்புவது எப்போதும் இலவசம்",
                "இல்லை, பச்சை சிக்னல் அல்லது இடது அம்புக்குறிக்கு காத்திருக்கவும்",
                "ஆம், முழுமையாக நின்று பாதை காலியாக இருந்தால் திரும்பலாம்"));
        list.add(q(9025,
                "மோட்டார் வாகனச் சட்டம் பிரிவு 129-ன் கீழ் இருசக்கர வாகனத்தில் ஹெல்மெட் அணிவதிலிருந்து யாருக்குச் சட்ட விலக்கு உண்டு?",
                "தலைப்பாகை (டர்பன்) அணியும் சீக்கிய இருசக்கர ஓட்டுநர்களுக்கு",
                "30 km/h-க்குக் குறைந்த வேகத்தில் பின்னால் அமர்பவர்களுக்கு",
                "குடியிருப்புத் தெருக்களில் மட்டுமே ஓட்டுபவர்களுக்கு",
                "தலைப்பாகை (டர்பன்) அணியும் சீக்கிய இருசக்கர ஓட்டுநர்களுக்கு"));
        list.add(q(9026,
                "உங்கள் ஓட்டுநர் உரிமம் நேற்று காலாவதியானது, பிரிவு 15-ல் 30 நாள் புதுப்பித்தல் சலுகை உள்ளது. இன்று ஓட்டலாமா?",
                "இல்லை, காலாவதி தேதிக்குப் பிறகு ஓட்டுவது சட்டவிரோதம்",
                "ஆம், 30 நாள் சலுகைக் காலத்தில் ஓட்டுவது சட்டப்பூர்வமானது",
                "இல்லை, காலாவதி தேதிக்குப் பிறகு ஓட்டுவது சட்டவிரோதம்",
                "ஆம், ஆன்லைன் புதுப்பித்தல் ரசீது உங்களிடம் இருந்தால்"));
        list.add(q(9027,
                "ஈரமான சாலையில் காரின் பின் சக்கரங்கள் திடீரென இடதுபுறம் (LEFT) சறுக்கினால் கட்டுப்படுத்த ஸ்டீயரிங்கை எங்கு திருப்ப வேண்டும்?",
                "ஆக்ஸிலரேட்டரை விட்டு ஸ்டீயரிங்கை மெதுவாக இடதுபுறம் திருப்பவும்",
                "சறுக்கலைத் தடுக்க ஸ்டீயரிங்கை மெதுவாக வலதுபுறம் திருப்பவும்",
                "ஸ்டீயரிங்கை நேராகப் பிடித்து பலமாக ABS பிரேக் அழுத்தவும்",
                "ஆக்ஸிலரேட்டரை விட்டு ஸ்டீயரிங்கை மெதுவாக இடதுபுறம் திருப்பவும்"));
        list.add(q(9028,
                "மோட்டார் வாகனச் சட்டம் பிரிவு 43-ன் கீழ் புதிய வாகனத்தின் தற்காலிகப் பதிவு (TR) பொதுவாக எவ்வளவு காலம் செல்லுபடியாகும்?",
                "1 மாதம் செல்லுபடியாகும் (புதுப்பிக்க முடியாது)",
                "வாங்கிய தேதியிலிருந்து 3 மாதங்கள் செல்லுபடியாகும்",
                "1 மாதம் செல்லுபடியாகும் (புதுப்பிக்க முடியாது)",
                "நிரந்தர RC வரும் வரை 45 நாட்கள் செல்லுபடியாகும்"));
        list.add(q(9029,
                "புதிய BS-VI தனியார் காருக்கு முதல்முறையாக மாசுக் கட்டுப்பாட்டு (PUC) சான்றிதழ் சட்டப்படி எப்போது தேவைப்படும்?",
                "முதல் பதிவுத் தேதியிலிருந்து 1 வருடத்திற்குப் பிறகு",
                "முதல் பதிவுத் தேதியிலிருந்து 6 மாதங்களுக்குப் பிறகு",
                "முதல் பதிவுத் தேதியிலிருந்து 1 வருடத்திற்குப் பிறகு",
                "முதல் பதிவுத் தேதியிலிருந்து 2 வருடங்களுக்குப் பிறகு"));
        list.add(q(9030,
                "திருத்தப்பட்ட பிரிவு 184-ன் கீழ் வாகனம் ஓட்டும்போது மொபைல் போனின் எந்தப் பயன்பாடு சட்டப்படி அனுமதிக்கப்பட்டுள்ளது?",
                "டேஷ்போர்டில் பொருத்திய போன் வழிசெலுத்தலுக்கு மட்டும்",
                "வயர்லெஸ் இயர்பட்ஸ் மூலம் ஹேண்ட்ஸ்-ஃப்ரீ குரல் அழைப்பு",
                "சிவப்பு சிக்னலில் நின்று வரைபடம் அல்லது செய்தி படிப்பது",
                "டேஷ்போர்டில் பொருத்திய போன் வழிசெலுத்தலுக்கு மட்டும்"));
        list.add(q(9031,
                "மத்திய மோட்டார் வாகன விதிகளின் (CMVR) கீழ் வாகன டயர்களில் இருக்க வேண்டிய குறைந்தபட்ச டிரெட் ஆழம் என்ன?",
                "குறைந்தபட்சம் 1.6 mm",
                "குறைந்தபட்சம் 1.0 mm",
                "குறைந்தபட்சம் 1.6 mm",
                "குறைந்தபட்சம் 2.5 mm"));
        list.add(q(9032,
                "இந்தியச் சாலைகளில் பழுதான வாகனத்தை இழுத்துச் செல்லும்போது (Towing) அனுமதிக்கப்பட்ட அதிகபட்ச வேக வரம்பு என்ன?",
                "25 km/h",
                "40 km/h",
                "25 km/h",
                "15 km/h"));
        list.add(q(9033,
                "பிரிவு 50-ன் கீழ் ஒரே மாநிலத்திற்குள் வாகன உரிமை மாற்றத்தை எத்தனை நாட்களுக்குள் RTO-வில் தெரிவிக்க வேண்டும்?",
                "மாற்றம் செய்த 14 நாட்களுக்குள்",
                "மாற்றம் செய்த 30 நாட்களுக்குள்",
                "மாற்றம் செய்த 14 நாட்களுக்குள்",
                "மாற்றம் செய்த 45 நாட்களுக்குள்"));
        list.add(q(9034,
                "திருத்தப்பட்ட பிரிவு 190(2)-ன் கீழ் செல்லுபடியாகும் PUC சான்றிதழ் இன்றி ஓட்டினால் முதல்முறை அதிகபட்ச அபராதம் என்ன?",
                "₹10,000 வரை அபராதம் மற்றும்/அல்லது 3 மாத சிறை",
                "₹2,000 வரை அபராதம் மற்றும்/அல்லது 1 மாத சிறை",
                "₹10,000 வரை அபராதம் மற்றும்/அல்லது 3 மாத சிறை",
                "₹5,000 அபராதம் மற்றும் 6 மாத உரிமம் இடைநீக்கம்"));
        list.add(q(9035,
                "பழைய காரை வாங்கும்போது அல்லது விற்கும்போது உரிமை மாற்றத்திற்கு எந்த இரண்டு RTO படிவங்கள் கட்டாயம் தேவை?",
                "படிவம் 29 மற்றும் படிவம் 30",
                "படிவம் 28 மற்றும் படிவம் 29",
                "படிவம் 29 மற்றும் படிவம் 30",
                "படிவம் 26 மற்றும் படிவம் 35"));
        list.add(q(9036,
                "கார் கடனை முழுமையாகச் செலுத்திய பிறகு RC-யில் இருந்து வங்கி அடமானத்தை (Hypothecation) நீக்க எந்த RTO படிவம் தேவை?",
                "படிவம் 35",
                "படிவம் 34",
                "படிவம் 35",
                "படிவம் 32"));
        list.add(q(9037,
                "இந்தியாவில் வழங்கப்படும் சர்வதேச ஓட்டுநர் அனுமதியின் (IDP) அதிகபட்ச செல்லுபடியாகும் காலம் எவ்வளவு?",
                "1 வருடம் (அல்லது DL முடியும் வரை)",
                "3 வருடங்கள் (அல்லது DL முடியும் வரை)",
                "1 வருடம் (அல்லது DL முடியும் வரை)",
                "வழங்கிய தேதியிலிருந்து 5 வருடங்கள்"));
        list.add(q(9038,
                "பிரிவு 134-ன் கீழ் காயம் ஏற்பட்ட விபத்து இடத்தில் காவலர் இல்லாதபோது எத்தனை மணி நேரத்திற்குள் காவல் நிலையத்தில் தெரிவிக்க வேண்டும்?",
                "24 மணி நேரத்திற்குள்",
                "48 மணி நேரத்திற்குள்",
                "24 மணி நேரத்திற்குள்",
                "12 மணி நேரத்திற்குள்"));
        list.add(q(9039,
                "இருவழிச் சாலையின் நடுவில் விட்டுவிட்டு வரும் வெள்ளைக் கோடும் அருகே தொடர் மஞ்சள் கோடும் இருந்தால் எப்போது கடந்து முந்தலாம்?",
                "உங்கள் பக்கத்தில் விட்டுவிட்டு வரும் கோடு இருந்தால் மட்டும்",
                "உங்கள் பக்கத்தில் தொடர் கோடு இருந்தால் மட்டும்",
                "உங்கள் பக்கத்தில் விட்டுவிட்டு வரும் கோடு இருந்தால் மட்டும்",
                "எதிர்புறச் சாலை 100 மீட்டர் வரை காலியாக இருந்தால்"));
        list.add(q(9040,
                "இந்தியாவில் புதிதாக வாங்கிய தனிநபர் (Non-Transport) காரின் பதிவுச் சான்றிதழ் (RC) ஆரம்பத்தில் எத்தனை ஆண்டுகள் செல்லுபடியாகும்?",
                "முதல் பதிவிலிருந்து 15 ஆண்டுகள்",
                "முதல் பதிவிலிருந்து 10 ஆண்டுகள்",
                "முதல் பதிவிலிருந்து 15 ஆண்டுகள்",
                "முதல் பதிவிலிருந்து 20 ஆண்டுகள்"));
        return list;
    }
}
