package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import com.vehicle.information.trending.rtoexam.rto.R;

public class Task_SymbolImageProvider {

    private static final int[] IMAGES_GUJARATI = {
            0,
            R.drawable.ic_symbol_2,       // 1: Compulsory keep left
            R.drawable.ic_symbol_1,       // 2: Stop
            R.drawable.ic_symbol_46,      // 3: Light refreshment (fixed from ic_symbol_56)
            R.drawable.ic_symbol_40,      // 4: Loose gravel (fixed from ic_symbol_42)
            R.drawable.ic_symbol_41,      // 5: Cycle crossing (fixed from ic_symbol_43)
            R.drawable.ic_symbol_38,      // 6: Left Y-intersection (fixed from ic_symbol_40)
            R.drawable.ic_symbol_37,      // 7: Right Y-intersection (fixed from ic_symbol_39)
            R.drawable.ic_symbol_10,      // 8: Narrow bridge ahead
            R.drawable.ic_symbol_51,      // 9: Rough road / hump (fixed from ic_symbol_38)
            R.drawable.ic_symbol_12,      // 10: Narrow road ahead
            R.drawable.ic_symbol_11,      // 11: Speed limit ends
            R.drawable.ic_symbol_13,      // 12: Guarded railway level crossing
            R.drawable.ic_symbol_18,      // 13: Side road right
            R.drawable.caution_10,        // 14: Major road ahead (fixed from ic_symbol_77)
            R.drawable.ic_symbol_31,      // 15: Right reverse bend (fixed from ic_symbol_32)
            R.drawable.ic_symbol_32,      // 16: Left reverse bend (fixed from ic_symbol_33)
            R.drawable.ic_symbol_30,      // 17: Left hairpin bend (fixed from ic_symbol_31)
            R.drawable.ic_symbol_29,      // 18: Right hairpin bend (fixed from ic_symbol_30)
            R.drawable.ic_mandtory_4,     // 19: Right turn prohibited (fixed from ic_symbol_72)
            R.drawable.ic_symbol_8,       // 20: U-turn prohibited
            R.drawable.ic_symbol_23,      // 21: Bullock cart prohibited
            R.drawable.ic_symbol_22,      // 22: Trucks prohibited
            R.drawable.ic_symbol_16,      // 23: Compulsory ahead or turn left
            R.drawable.ic_symbol_15,      // 24: Cross road ahead
            R.drawable.ic_symbol_27,      // 25: Compulsory ahead or turn right
            R.drawable.ic_symbol_17,      // 26: Compulsory sound horn
            R.drawable.ic_symbol_7,       // 27: Parking this side (right)
            R.drawable.ic_symbol_34,      // 28: Axle weight limit (fixed from ic_symbol_35)
            R.drawable.ic_symbol_44,      // 29: Men at work (fixed from ic_symbol_46)
            R.drawable.ic_symbol_35,      // 30: Roundabout (fixed from ic_symbol_37)
            R.drawable.ic_symbol_33,      // 31: Y-intersection (fixed from ic_symbol_34)
            R.drawable.ic_symbol_76,      // 32: No through road (fixed from ic_symbol_80)
            R.drawable.ic_symbol_81,      // 33: One way
            R.drawable.ic_symbol_47,      // 34: Steep ascent (fixed from ic_symbol_49)
            R.drawable.ic_symbol_48,      // 35: Steep descent (fixed from ic_symbol_50)
            R.drawable.ic_symbol_66,      // 36: Compulsory turn left (fixed from ic_symbol_70)
            R.drawable.ic_symbol_19,      // 37: No stopping or standing
            R.drawable.ic_symbol_67,      // 38: Hospital (fixed from ic_symbol_76)
            R.drawable.ic_symbol_69,      // 39: Compulsory turn right (fixed from ic_symbol_73)
            R.drawable.ic_symbol_134,     // 40: Staggered intersection
            R.drawable.ic_symbol_71,      // 41: Side road left
            R.drawable.ic_symbol_49,      // 42: Road widens ahead (fixed from ic_symbol_51)
            R.drawable.ic_symbol_14,      // 43: Overtaking prohibited
            R.drawable.ic_symbol_3,       // 44: Give way
            R.drawable.ic_symbol_4,       // 45: No entry
            R.drawable.ic_symbol_5,       // 46: Right hand curve
            R.drawable.caution_4,         // 47: Left hand curve (fixed from ic_symbol_29)
            R.drawable.ic_symbol_9,       // 48: Horn prohibited
            R.drawable.ic_symbol_6,       // 49: Pedestrian crossing
            R.drawable.ic_symbol_24,      // 50: Pedestrians prohibited
            R.drawable.ic_symbol_75,      // 51: Resting place
            R.drawable.ic_symbol_79,      // 52: Unguarded railway level crossing
            R.drawable.ic_symbol_43,      // 53: School ahead (fixed from ic_symbol_45)
            R.drawable.ic_symbol_20,      // 54: Go straight
            R.drawable.ic_mandtory_8,     // 55: Vehicles prohibited both directions (fixed from ic_symbol_74)
            R.drawable.ic_symbol_45,      // 56: Falling rocks (fixed from ic_symbol_47)
            R.drawable.ic_symbol_53,      // 57: No through side road (fixed from ic_symbol_55)
            R.drawable.ic_symbol_52,      // 58: Barrier ahead (fixed from ic_symbol_54)
            R.drawable.ic_symbol_39,      // 59: Slippery road (fixed from ic_symbol_41)
            R.drawable.ic_symbol_21,      // 60: All motor vehicles prohibited
            R.drawable.ic_symbol_65,      // 61: No parking (fixed from ic_symbol_69)
            R.drawable.ic_symbol_96,      // 62: Hump or speed breaker
            R.drawable.ic_symbol_54,      // 63: Ferry service (fixed from ic_symbol_48)
            R.drawable.caution_19,        // 64: Gap in median (fixed from ic_symbol_52)
            R.drawable.ic_symbol_42,      // 65: Cattle crossing (fixed from ic_symbol_44)
            R.drawable.ic_symbol_55,      // 66: Parking both sides (fixed from ic_symbol_57)
            R.drawable.ic_symbol_59,      // 67: Petrol pump (fixed from ic_symbol_61)
            R.drawable.ic_symbol_58,      // 68: Taxi/car parking (fixed from ic_symbol_60)
            R.drawable.ic_symbol_57,      // 69: Auto rickshaw parking (fixed from ic_symbol_59)
            R.drawable.ic_symbol_56,      // 70: Scooter/motorcycle parking (fixed from ic_symbol_58)
            R.drawable.ic_symbol_85,      // 71: T-intersection (slow down & proceed with caution)
            R.drawable.ic_symbol_26,      // 72: Speed limit 50 km/h
            R.drawable.ic_symbol_25,      // 73: Left turn prohibited
            R.drawable.ic_symbol_63,      // 74: Driver signal - intend to stop (fixed from ic_symbol_66)
            R.drawable.ic_symbol_64,      // 75: Driver signal - allow overtaking (fixed from ic_symbol_67)
            R.drawable.ic_drive_4,        // 76: Driver signal - intend to slow down (fixed from ic_symbol_65)
            R.drawable.ic_symbol_60,      // 77: Driver signal - intend to turn right (fixed from ic_symbol_63)
            R.drawable.ic_symbol_61,      // 78: Driver signal - intend to turn left (fixed from ic_symbol_64)
            R.drawable.ic_symbol_204,     // 79: Broken white center line
            80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 94, 95, 96, 97, 98, 99, 100,
            43, 39, 46, 47, 48, 49, 70, 91, 92, 93, 94, 96, 100, 101, 77, 115, 114, 56, 119, 120,
            121, 122, 123, 124, 125, 126, 127, 128, 129, 130, 131, 132, 133, 134, 133, 136, 137, 138, 139, 140,
            141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 154, 155, 156, 157, 158, 159, 160,
            161, 162, 163, 164, 165, 166, 167, 168, 169, 170, 171, 172, 173, 174, 175, 176, 177, 178, 179, 180,
            181, 182, 183, 184, 185, 186, 187, 188, 189, 190, 191, 192, 193, 194, 195, 196, 197, 198, 199, 200
    };

    private static final int[] IMAGES_HINDI_REGIONAL = {
            1, 2,
            R.drawable.ic_symbol_1,       // 2: Stop
            4,
            R.drawable.ic_symbol_66,      // 4: Compulsory turn left (fixed from ic_symbol_70)
            6,
            R.drawable.ic_symbol_3,       // 6: Give way
            8,
            R.drawable.ic_symbol_81,      // 8: One way
            10,
            R.drawable.ic_symbol_8,       // 10: U-turn prohibited
            12,
            R.drawable.ic_symbol_6,       // 12: Pedestrian crossing
            14,
            R.drawable.ic_symbol_7,       // 14: Parking this side
            16,
            R.drawable.ic_mandtory_4,     // 16: Right turn prohibited (fixed from ic_symbol_72)
            18,
            R.drawable.ic_symbol_9,       // 18: Horn prohibited
            20,
            R.drawable.ic_symbol_10,      // 20: Narrow bridge ahead
            22,
            R.drawable.ic_symbol_67,      // 22: Hospital (fixed from ic_symbol_76)
            24,
            R.drawable.ic_symbol_78,      // 24: First aid post
            26,
            R.drawable.ic_symbol_75,      // 26: Resting place
            28,
            R.drawable.ic_symbol_11,      // 28: Restriction ends
            30,
            R.drawable.ic_symbol_12,      // 30: Narrow road ahead
            32,
            R.drawable.ic_symbol_79,      // 32: Unguarded railway crossing (fixed from ic_symbol_84)
            34,
            R.drawable.ic_symbol_14,      // 34: Overtaking prohibited
            36,
            R.drawable.ic_symbol_15,      // 36: Cross road
            38,
            R.drawable.ic_symbol_4,       // 38: No entry
            40,
            R.drawable.ic_symbol_71,      // 40: Side road left
            42,
            R.drawable.ic_symbol_17,      // 42: Compulsory sound horn
            44,
            R.drawable.ic_symbol_69,      // 44: Compulsory turn right (fixed from ic_symbol_85)
            46,
            R.drawable.ic_symbol_65,      // 46: No parking (fixed from ic_symbol_69)
            48,
            R.drawable.ic_symbol_70,      // 48: One way (fixed from ic_symbol_86)
            50,
            R.drawable.ic_symbol_21,      // 50: All motor vehicles prohibited
            52,
            R.drawable.ic_symbol_22,      // 52: Trucks prohibited
            54, 55,
            R.drawable.ic_symbol_24,      // 55: Pedestrians prohibited
            57,
            R.drawable.ic_symbol_25,      // 57: Left turn prohibited
            59,
            R.drawable.ic_symbol_26,      // 59: Speed limit 50
            61,
            R.drawable.ic_mandtory_13,    // 61: Width limit 2m (fixed from ic_symbol_87)
            63,
            R.drawable.ic_symbol_83,      // 63: Height limit 3.5m (fixed from ic_symbol_88)
            65,
            R.drawable.ic_symbol_19,      // 65: No stopping or standing
            67,
            R.drawable.ic_symbol_20,      // 67: Ahead only
            69,
            R.drawable.ic_symbol_16,      // 69: Compulsory ahead or turn left
            71,
            R.drawable.ic_symbol_2,       // 71: Compulsory keep left
            73,
            R.drawable.ic_symbol_5,       // 73: Right hand curve
            75,
            R.drawable.caution_4,         // 75: Left hand curve (fixed from ic_symbol_29)
            77,
            R.drawable.ic_symbol_29,      // 77: Right hairpin bend (fixed from ic_symbol_30)
            79,
            R.drawable.ic_symbol_30,      // 79: Left hairpin bend (fixed from ic_symbol_31)
            R.drawable.ic_symbol_31,      // 80: Right reverse bend (fixed from ic_symbol_32)
            82,
            R.drawable.ic_symbol_32,      // 82: Left reverse bend (fixed from ic_symbol_33)
            84,
            R.drawable.ic_symbol_34,      // 84: Axle weight limit (fixed from ic_symbol_89)
            R.drawable.ic_symbol_18,      // 85: Side road right
            87,
            R.drawable.ic_symbol_85,      // 87: T-intersection (fixed from ic_symbol_90)
            89,
            R.drawable.ic_symbol_35,      // 89: Roundabout (fixed from ic_symbol_37)
            91,
            R.drawable.ic_symbol_51,      // 91: Rough road / hump (fixed from ic_symbol_38)
            93,
            R.drawable.ic_symbol_74,      // 93: Guarded level crossing (fixed from ic_symbol_79)
            95,
            R.drawable.ic_symbol_38,      // 95: Left Y-intersection (fixed from ic_symbol_40)
            97,
            R.drawable.ic_symbol_37,      // 97: Right Y-intersection (fixed from ic_symbol_39)
            99,
            R.drawable.ic_symbol_33,      // 99: Y-intersection (fixed from ic_symbol_34)
            101,
            R.drawable.ic_symbol_27,      // 101: Compulsory ahead or turn right
            103,
            R.drawable.ic_symbol_39,      // 103: Slippery road (fixed from ic_symbol_41)
            105,
            R.drawable.ic_symbol_40,      // 105: Loose gravel (fixed from ic_symbol_42)
            107,
            R.drawable.ic_symbol_41,      // 107: Cycle crossing (fixed from ic_symbol_43)
            109,
            R.drawable.ic_symbol_42,      // 109: Cattle crossing (fixed from ic_symbol_44)
            111,
            R.drawable.ic_symbol_43,      // 111: School ahead (fixed from ic_symbol_45)
            113,
            R.drawable.ic_symbol_44,      // 113: Men at work (fixed from ic_symbol_46)
            115,
            R.drawable.ic_symbol_45,      // 115: Falling rocks (fixed from ic_symbol_47)
            117,
            R.drawable.ic_symbol_54,      // 117: Ferry ahead (fixed from ic_symbol_56)
            R.drawable.ic_symbol_47,      // 118: Steep ascent (fixed from ic_symbol_49)
            120,
            R.drawable.ic_symbol_48,      // 120: Steep descent (fixed from ic_symbol_50)
            122,
            R.drawable.ic_symbol_49,      // 122: Road widens ahead (fixed from ic_symbol_51)
            124,
            R.drawable.caution_19,        // 124: Gap in median (fixed from ic_symbol_52)
            126,
            R.drawable.ic_symbol_51,      // 126: Hump or rough road (fixed from ic_symbol_53)
            128,
            R.drawable.ic_symbol_52,      // 128: Barrier ahead (fixed from ic_symbol_54)
            130,
            R.drawable.ic_symbol_53,      // 130: No through side road (fixed from ic_symbol_55)
            R.drawable.ic_symbol_76,      // 131: No through road (fixed from ic_symbol_80)
            133,
            R.drawable.ic_symbol_55,      // 133: Parking both sides (fixed from ic_symbol_57)
            133,
            R.drawable.ic_symbol_56,      // 135: Parking scooters/motorcycles (fixed from ic_symbol_58)
            137,
            R.drawable.ic_symbol_58,      // 137: Parking taxi/car (fixed from ic_symbol_60)
            139,
            R.drawable.ic_symbol_57,      // 139: Parking auto-rickshaw (fixed from ic_symbol_59)
            141,
            R.drawable.ic_symbol_60,      // 141: Intend turn right (fixed from ic_symbol_63)
            143,
            R.drawable.ic_symbol_61,      // 143: Intend turn left (fixed from ic_symbol_64)
            145,
            R.drawable.ic_drive_4,        // 145: Intend slow down (fixed from ic_symbol_65)
            147,
            R.drawable.ic_symbol_63,      // 147: Intend stop (fixed from ic_symbol_66)
            149,
            R.drawable.traffic_police_7,  // 149: Stop vehicles from behind (fixed from _symbol_91)
            151,
            R.drawable.traffic_police_1,  // 151: Stop vehicles from behind and front (fixed from ic_symbol_92)
            153,
            R.drawable.traffic_police_6,  // 153: Stop vehicles from front (fixed from ic_symbol_93)
            155, 156, 157, 158, 159, 160, 161, 162, 163, 164, 165, 166, 167, 168, 169, 170, 171, 172, 173, 174, 175, 176, 177, 178, 1, 180,
            181, 182, 183, 184, 185, 186, 187, 188, 189, 190, 191, 192, 193, 194, 195, 196, 197, 198, 199,
            R.drawable.ic_mandtory_8,     // 199: Both directions prohibited (fixed from ic_symbol_74)
            R.drawable.ic_symbol_94, 202, 203,
            R.drawable.ic_symbol_90,      // 203: Cycle prohibited (fixed from ic_symbol_95)
            R.drawable._symbol_91,        // 204: Length limit 10m (fixed from ic_symbol_96)
            R.drawable.ic_symbol_92,      // 205: Compulsory bus stop (fixed from ic_symbol_97)
            R.drawable.ic_symbol_93,      // 206: Compulsory cycle track (fixed from ic_symbol_98)
            R.drawable.ic_symbol_94,      // 207: Load limit 5T (fixed from ic_symbol_99)
            R.drawable.ic_symbol_95,      // 208: Tongas prohibited (fixed from ic_symbol_100)
            210, 211, 212,
            R.drawable.ic_symbol_72,      // 212: Staggered intersection (fixed from ic_symbol_76)
            R.drawable.caution_10,        // 213: Major road ahead (fixed from ic_symbol_77)
            R.drawable.ic_symbol_73,      // 214: Cross / Major road ahead (fixed from ic_symbol_123)
            R.drawable.ic_symbol_96,      // 215: Speed breaker (fixed from ic_symbol_101)
            R.drawable.ic_symbol_97,      // 216: Guarded level crossing 50-100m (fixed from ic_symbol_102)
            R.drawable.ic_symbol_98,      // 217: Direction sign (fixed from ic_symbol_103)
            R.drawable.ic_symbol_99,      // 218: Place identification (fixed from ic_symbol_104)
            R.drawable.ic_symbol_100,     // 219: Advance direction sign (fixed from ic_symbol_105)
            R.drawable.ic_symbol_102,     // 220: Reassurance sign (fixed from ic_symbol_106)
            R.drawable.ic_symbol_101,     // 221: Destination / distance sign (fixed from ic_symbol_107)
            R.drawable.ic_symbol_59,      // 222: Petrol pump (fixed from ic_symbol_61)
            R.drawable.ic_symbol_103,     // 223: Eating place (fixed from ic_symbol_108)
            R.drawable.ic_symbol_46,      // 224: Light refreshment (fixed from ic_symbol_48)
            R.drawable.ic_symbol_104,     // 225: Flood gauge (fixed from ic_symbol_109)
            227, 228, 229, 231, 232, 233, 232, 233, 234, 235, 236, 237, 238, 239,
            R.drawable.ic_symbol_105,     // 240: Green traffic light (fixed from ic_symbol_110)
            R.drawable.ic_symbol_106,     // 241: Red traffic light (fixed from ic_symbol_111)
            242, 243, 244, 245, 246, 247, 248, 249, 250, 251, 252, 253, 254, 255, 256, 257, 258, 259, 260,
            261, 262, 263, 264, 265, 266, 267, 268, 269, 270, 271, 272, 273, 274, 275, 276, 277, 278, 279, 280,
            281, 282, 283, 284, 285, 286, 287, 288, 289, 290, 291, 292, 293, 294, 295, 296, 297, 298, 299,
            R.drawable.ic_symbol_107,     // 300: Triangle = warning (fixed from ic_symbol_112)
            R.drawable.ic_symbol_108,     // 301: Square/rectangle = informatory (fixed from ic_symbol_113)
            R.drawable.ic_symbol_109,     // 302: Red circle = prohibitory (fixed from ic_symbol_114)
            R.drawable.ic_symbol_110,     // 303: Blue circle = compulsory (fixed from ic_symbol_115)
            304, 305, 306, 307, 308, 309, 310,
            R.drawable.ic_symbol_112,     // 311: Continuous yellow edge line (fixed from ic_symbol_116)
            R.drawable.ic_symbol_112,     // 312: Double continuous yellow edge line (fixed from ic_symbol_117)
            R.drawable.caution_4,         // 313: Left curve (fixed from ic_symbol_118)
            314, 315,
            R.drawable.ic_symbol_114,     // 316: Two continuous yellow center lines (fixed from ic_symbol_119)
            R.drawable.ic_symbol_115,     // 317: Single continuous yellow center line (fixed from ic_symbol_120)
            R.drawable.ic_symbol_3,       // 318: Give way (fixed from ic_symbol_121)
            R.drawable.ic_symbol_1,       // 319: Stop (fixed from ic_symbol_122)
            320, 321, 322, 323, 324, 325, 326, 327, 328, 329, 330, 331, 332, 333, 334, 335, 336, 337, 338, 339,
            340, 341, 342, 343, 344, 345, 346, 347, 348, 349, 350, 351, 352, 353, 354, 355, 356, 357, 358, 359,
            360, 361, 362, 363, 364, 365, 366, 367, 368, 369, 370, 371, 372, 373, 374, 375, 376, 377, 378, 379,
            380, 381, 382, 383, 384, 385, 386, 387, 388, 389, 390, 391, 392, 393, 394, 395, 396, 397, 398, 399,
            400, 301, 302, 403, 404, 405, 406, 407, 408, 409, 410, 411, 412, 413, 414, 415, 416, 417, 418, 419,
            420, 421, 422, 423, 424, 425, 426, 427
    };

    private static final int[] IMAGES_ENGLISH = {
            0, 1, 2, 3, 4, 5,
            R.drawable.ic_symbol_3,       // 6: Give Way
            7, 8, 9, 10,
            R.drawable.ic_symbol_19,      // 11: No Stopping or Standing
            R.drawable.ic_symbol_6,       // 12: Pedestrian Crossing
            13, 14,
            R.drawable.ic_symbol_12,      // 15: Narrow Road Ahead
            16, 17, 18, 19, 20, 21,
            R.drawable.ic_symbol_25,      // 22: Left Turn Prohibited
            R.drawable.ic_symbol_26,      // 23: Speed Limit 50 km/h
            24, 25,
            R.drawable.ic_symbol_15,      // 26: Cross Road Ahead
            R.drawable.ic_symbol_17,      // 27: Compulsory Sound Horn
            28, 29, 30,
            R.drawable.ic_symbol_20,      // 31: Compulsory Ahead Only
            R.drawable.ic_symbol_21,      // 32: All Motor Vehicles Prohibited
            R.drawable.ic_symbol_22,      // 33: Trucks Prohibited
            R.drawable.ic_symbol_79,      // 34: Unguarded Railway Level Crossing
            R.drawable.ic_symbol_24,      // 35: Pedestrians Prohibited
            36,
            R.drawable.ic_symbol_27,      // 37: Compulsory Ahead or Turn Right
            R.drawable.ic_symbol_35,      // 38: Roundabout
            R.drawable.ic_symbol_42,      // 39: Cattle Crossing
            40,
            R.drawable.ic_symbol_45,      // 41: Falling Rocks
            42,
            R.drawable.ic_symbol_46,      // 43: Light Refreshment
            44, 45, 46, 47,
            R.drawable.ic_symbol_59,      // 48: Petrol Pump
            R.drawable.ic_symbol_67,      // 49: Hospital
            R.drawable.ic_symbol_78,      // 50: First Aid Post
            51,
            R.drawable.ic_symbol_75,      // 52: Resting Place
            53, 54,
            R.drawable.ic_symbol_96,      // 55: Hump or Rough Road
            56, 57, 58, 59,
            R.drawable.ic_symbol_85,      // 60: T-Intersection
            R.drawable.ic_symbol_65,      // 61: No Parking
            62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73,
            R.drawable.ic_symbol_39,      // 74: Slippery Road
            R.drawable.ic_symbol_1,       // 75: Stop
            R.drawable.ic_mandtory_4,     // 76: Right Turn Prohibited
            77, 78,
            R.drawable.ic_symbol_16,      // 79: Compulsory Ahead or Turn Left
            80, 81, 82, 83, 84, 85,
            R.drawable.ic_symbol_73,      // 86: Cross / Major Road Intersection
            87, 88, 89,
            R.drawable.ic_symbol_4,       // 90: No Entry
            91,
            R.drawable.ic_symbol_83,      // 92: Height Limit 3.5m
            93, 94, 95, 96, 97, 98, 99, 100,
            R.drawable.ic_symbol_44,      // 101: Men at Work
            102,
            R.drawable.ic_symbol_8,       // 103: U-Turn Prohibited
            104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120,
            121, 122, 123, 124, 125, 126, 127, 128, 129, 130,
            R.drawable.ic_symbol_43,      // 131: School Ahead
            132, 133, 134, 135, 136, 137, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150,
            151, 152, 153, 154, 155, 156, 157, 158, 159, 160, 161, 162, 163, 164, 165, 166, 167, 168, 169, 170,
            171, 172, 173, 174, 175, 176, 177, 178, 179, 180, 181, 182, 183, 184, 185, 186, 187, 188,
            R.drawable.ic_symbol_10,      // 189: Narrow Bridge Ahead
            190, 191,
            R.drawable.ic_symbol_14,      // 192: Overtaking Prohibited
            193,
            R.drawable.ic_symbol_13,      // 194: Guarded Railway Level Crossing
            195, 196,
            R.drawable.ic_symbol_9,       // 197: Horn Prohibited
            198, 199,
            R.drawable.ic_symbol_94       // 200: Load Limit 5 Tonnes
    };

    public static int[] getImagesForLanguage(String language) {
        if ("gujarati".equalsIgnoreCase(language)) {
            return IMAGES_GUJARATI;
        } else if ("hindi".equalsIgnoreCase(language) || "marathi".equalsIgnoreCase(language)
                || "kannada".equalsIgnoreCase(language) || "telugu".equalsIgnoreCase(language)
                || "tamil".equalsIgnoreCase(language)) {
            return IMAGES_HINDI_REGIONAL;
        } else {
            return IMAGES_ENGLISH;
        }
    }
}
