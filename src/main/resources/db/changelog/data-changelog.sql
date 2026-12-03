-- liquibase formatted sql

-- changeset Patai Zoltan:add-default-food-types
-- Adds default food types to FoodType
-- rollback DELETE FROM food_type;
INSERT INTO food_type (food_type_id, name, multiplier, user_id, is_deleted)
VALUES (1, 'Gyümölcsök', 30, NULL, false),
       (2, 'Zöldségek', 40, NULL, false),
       (3, 'Gabonafélék és pékáruk', 50, NULL, false),
       (4, 'Tej és tejtermékek', 50, NULL, false),
       (5, 'Húsok és baromfik', 50, NULL, false),
       (6, 'Halak és tenger gyümölcsei', 50, NULL, false),
       (7, 'Tojás', 50, NULL, false),
       (8, 'Hüvelyesek', 45, NULL, false),
       (9, 'Diófélék és olajos magvak', 50, NULL, false),
       (10, 'Zsírok és olajok', 50, NULL, false),
       (11, 'Édességek', 50, NULL, false),
       (12, 'Italok', 50, NULL, false);

-- changeset Patai Zoltan:add-default-food
-- Adds default food to Food
-- rollback DELETE FROM food;
INSERT INTO food (name, protein, calories, user_id, food_type_id, phenylalanine, is_deleted)
VALUES ('Alma (nyers, héjával)', 0.26, 52.00, NULL, 1, 7.00, false),
       ('Körte (nyers)', 0.36, 57.00, NULL, 1, 11.00, false),
       ('Banán (nyers)', 1.09, 89.00, NULL, 1, 49.00, false),
       ('Narancs (nyers)', 0.94, 47.00, NULL, 1, 31.00, false),
       ('Citrom (nyers, héj nélkül)', 1.10, 29.00, NULL, 1, 29.00, false),
       ('Eper (nyers)', 0.67, 32.00, NULL, 1, 26.00, false),
       ('Málna (nyers)', 1.20, 52.00, NULL, 1, 41.00, false),
       ('Őszibarack (nyers)', 0.91, 39.00, NULL, 1, 34.00, false),
       ('Sárgabarack (nyers)', 1.40, 48.00, NULL, 1, 42.00, false),
       ('Szilva (nyers)', 0.70, 46.00, NULL, 1, 23.00, false),
       ('Görögdinnye (nyers)', 0.61, 30.00, NULL, 1, 16.00, false),
       ('Sárgadinnye (nyers)', 0.84, 34.00, NULL, 1, 25.00, false),
       ('Szőlő (nyers)', 0.72, 69.00, NULL, 1, 22.00, false),
       ('Kivi (nyers)', 1.14, 61.00, NULL, 1, 38.00, false),
       ('Ananász (nyers)', 0.54, 50.00, NULL, 1, 18.00, false),
       ('Meggy (nyers)', 1.00, 50.00, NULL, 1, 30.00, false),
       ('Cseresznye (nyers)', 1.06, 63.00, NULL, 1, 33.00, false),
       ('Áfonya (kék áfonya, nyers)', 0.74, 57.00, NULL, 1, 26.00, false),
       ('Grapefruit (nyers, rózsaszín/piros)', 0.77, 42.00, NULL, 1, 13.00, false),
       ('Avokádó (nyers)', 2.00, 160.00, NULL, 1, 97.00, false),
       ('Aszalt szilva', 2.18, 240.00, NULL, 1, 52.00, false),
       ('Datolya (medjool)', 1.81, 277.00, NULL, 1, 48.00, false),
       ('Füge (nyers)', 0.75, 74.00, NULL, 1, 18.00, false),

       ('Burgonya (nyers, héj nélkül)', 2.05, 77.00, NULL, 2, 92.00, false),
       ('Sárgarépa (nyers)', 0.93, 41.00, NULL, 2, 38.00, false),
       ('Fejes káposzta (nyers)', 1.28, 25.00, NULL, 2, 39.00, false),
       ('Kelbimbó (nyers)', 3.38, 43.00, NULL, 2, 137.00, false),
       ('Karfiol (nyers)', 1.92, 25.00, NULL, 2, 67.00, false),
       ('Brokkoli (nyers)', 2.82, 34.00, NULL, 2, 116.00, false),
       ('Paradicsom (nyers)', 0.88, 18.00, NULL, 2, 28.00, false),
       ('Paprika (zöld, nyers)', 0.86, 20.00, NULL, 2, 31.00, false),
       ('Paprika (piros, kaliforniai, nyers)', 0.99, 31.00, NULL, 2, 35.00, false),
       ('Uborka (nyers, hámozva)', 0.59, 12.00, NULL, 2, 20.00, false),
       ('Vöröshagyma (nyers)', 1.10, 40.00, NULL, 2, 34.00, false),
       ('Fokhagyma (nyers)', 6.36, 149.00, NULL, 2, 183.00, false),
       ('Főzőtök / Cukkini (nyers)', 1.21, 17.00, NULL, 2, 45.00, false),
       ('Padlizsán (nyers)', 0.98, 25.00, NULL, 2, 48.00, false),
       ('Spenót (nyers)', 2.86, 23.00, NULL, 2, 141.00, false),
       ('Fejes saláta (nyers)', 1.36, 15.00, NULL, 2, 53.00, false),
       ('Cékla (nyers)', 1.61, 43.00, NULL, 2, 60.00, false),
       ('Kerti retek (nyers)', 0.68, 16.00, NULL, 2, 22.00, false),
       ('Csiperkegomba (fehér, nyers)', 3.09, 22.00, NULL, 2, 114.00, false),
       ('Kukorica (csemege, sárga, nyers)', 3.22, 86.00, NULL, 2, 142.00, false),
       ('Zeller (szárzeller, nyers)', 0.69, 14.00, NULL, 2, 20.00, false),
       ('Petrezselyemzöld (friss)', 2.97, 36.00, NULL, 2, 145.00, false),
       ('Póréhagyma (nyers)', 1.50, 61.00, NULL, 2, 55.00, false),
       ('Jégsaláta (nyers)', 0.90, 14.00, NULL, 2, 23.00, false),
       ('Római saláta (nyers)', 1.23, 17.00, NULL, 2, 65.00, false),
       ('Spárga (nyers)', 2.20, 20.00, NULL, 2, 75.00, false),
       ('Sütőtök (nyers)', 1.00, 26.00, NULL, 2, 32.00, false),
       ('Cukkini (nyers, héjával)', 1.21, 17.00, NULL, 2, 43.00, false),
       ('Vöröskáposzta (nyers)', 1.43, 31.00, NULL, 2, 36.00, false),
       ('Zöldbab (nyers)', 1.83, 31.00, NULL, 2, 67.00, false),
       ('Csiperkegomba (barna / csiperke, nyers)', 2.50, 22.00, NULL, 2, 97.00, false),

       ('Búzaliszt (finomliszt, BL55)', 10.33, 364.00, NULL, 3, 546.00, false),
       ('Búzaliszt (teljes kiőrlésű)', 13.70, 340.00, NULL, 3, 672.00, false),
       ('Fehér kenyér', 8.85, 266.00, NULL, 3, 473.00, false),
       ('Barna / teljes kiőrlésű búza kenyér', 12.45, 252.00, NULL, 3, 642.00, false),
       ('Rozskenyér', 8.50, 259.00, NULL, 3, 394.00, false),
       ('Fehér rizs (száraz, közepes szemű)', 6.61, 360.00, NULL, 3, 347.00, false),
       ('Barna rizs (száraz, hosszú szemű)', 7.54, 367.00, NULL, 3, 388.00, false),
       ('Száraztészta (durum, főzetlen)', 13.04, 371.00, NULL, 3, 666.00, false),
       ('Zabpehely (nyers)', 16.89, 389.00, NULL, 3, 895.00, false),
       ('Kukoricadara', 8.12, 362.00, NULL, 3, 401.00, false),
       ('Kuszkusz (száraz)', 12.76, 376.00, NULL, 3, 645.00, false),
       ('Árpagyöngy / Gersli (száraz)', 9.91, 352.00, NULL, 3, 556.00, false),
       ('Köles (száraz)', 11.02, 378.00, NULL, 3, 580.00, false),
       ('Hajdina (száraz, hajdinaliszt)', 12.62, 335.00, NULL, 3, 495.00, false),
       ('Pitakenyér (fehér)', 9.10, 275.00, NULL, 3, 446.00, false),

       ('Tehéntej (teljes, 3.25% zsírtartalom)', 3.15, 61.00, NULL, 4, 159.00, false),
       ('Tehéntej (félzsíros, 1.5% - 2% zsírtartalom)', 3.30, 50.00, NULL, 4, 163.00, false),
       ('Natúr joghurt (egész tejből)', 3.47, 61.00, NULL, 4, 172.00, false),
       ('Tehéntúró (félzsíros)', 11.12, 98.00, NULL, 4, 538.00, false),
       ('Trappista / Gouda sajt', 24.94, 356.00, NULL, 4, 1342.00, false),
       ('Cheddar sajt', 24.90, 403.00, NULL, 4, 1310.00, false),
       ('Mozzarella sajt (teljes tejből)', 22.17, 300.00, NULL, 4, 1148.00, false),
       ('Tejföl (kb. 20% zsírtartalom)', 2.44, 198.00, NULL, 4, 115.00, false),
       ('Vaj (sótlan)', 0.85, 717.00, NULL, 4, 38.00, false),
       ('Parmezán sajt (reszelt)', 28.42, 420.00, NULL, 4, 1538.00, false),
       ('Feta sajt', 14.21, 265.00, NULL, 4, 675.00, false),
       ('Gouda sajt', 24.94, 356.00, NULL, 4, 1431.00, false),
       ('Habtejszín (36% zsírtartalom)', 2.84, 340.00, NULL, 4, 130.00, false),

       ('Egész tojás (friss, nyers)', 12.56, 143.00, NULL, 7, 680.00, false),
       ('Tojásfehérje (friss, nyers)', 10.90, 52.00, NULL, 7, 655.00, false),
       ('Tojássárgája (friss, nyers)', 15.86, 322.00, NULL, 7, 687.00, false),

       ('Csirkemellfilé (nyers, bőr nélkül)', 22.50, 120.00, NULL, 5, 897.00, false),
       ('Csirkecomb (felsőcomb, nyers, bőr nélkül)', 19.73, 121.00, NULL, 5, 778.00, false),
       ('Pulykamell (nyers)', 23.66, 111.00, NULL, 5, 915.00, false),
       ('Sertéstarja (nyers)', 17.51, 234.00, NULL, 5, 725.00, false),
       ('Sertéskaraj (nyers, sovány)', 21.68, 143.00, NULL, 5, 874.00, false),
       ('Marhalapocka / marhahús (sovány, nyers)', 21.80, 146.00, NULL, 5, 883.00, false),
       ('Marhacomb (sovány, nyers)', 22.31, 141.00, NULL, 5, 905.00, false),
       ('Darált marhahús (80% hús / 20% zsír, nyers)', 17.17, 254.00, NULL, 5, 670.00, false),
       ('Kacsahús (hús és bőr, nyers)', 11.49, 404.00, NULL, 5, 459.00, false),
       ('Pulykacomb (hús és bőr, nyers)', 19.54, 144.00, NULL, 5, 769.00, false),
       ('Bárányhús (darált, nyers)', 16.56, 282.00, NULL, 5, 674.00, false),

       ('Ponty (nyers)', 17.83, 127.00, NULL, 6, 699.00, false),
       ('Lazac (atlanti, nyers)', 20.42, 208.00, NULL, 6, 796.00, false),
       ('Tonhal (sárgaúszójú, nyers)', 24.40, 109.00, NULL, 6, 968.00, false),
       ('Tőkehal (atlanti, nyers)', 17.81, 82.00, NULL, 6, 696.00, false),
       ('Garnélarák (nyers)', 13.61, 71.00, NULL, 6, 593.00, false),
       ('Pisztráng (sült)', 26.63, 190.00, NULL, 6, 1040.00, false),
       ('Hering (atlanti, nyers)', 17.96, 158.00, NULL, 6, 701.00, false),

       ('Lencse (száraz)', 25.80, 353.00, NULL, 8, 1319.00, false),
       ('Szárazbab (fehér, nyers)', 23.36, 337.00, NULL, 8, 1243.00, false),
       ('Csicseriborsó (száraz)', 19.30, 364.00, NULL, 8, 1070.00, false),
       ('Sárgaborsó / Zöldborsó (száraz)', 24.55, 341.00, NULL, 8, 1118.00, false),
       ('Zöldborsó (friss, nyers)', 5.42, 81.00, NULL, 2, 239.00, false),
       ('Szójabab (száraz mag, nyers)', 36.49, 446.00, NULL, 8, 2122.00, false),
       ('Vörösbab / Kidney bab (száraz, nyers)', 22.53, 337.00, NULL, 8, 1218.00, false),

       ('Dió (szárított)', 15.23, 654.00, NULL, 9, 686.00, false),
       ('Mogyoró (földimogyoró, nyers)', 25.80, 567.00, NULL, 9, 1377.00, false),
       ('Mandula', 21.15, 579.00, NULL, 9, 1120.00, false),
       ('Napraforgómag (hántolt, szárított)', 20.78, 584.00, NULL, 9, 932.00, false),
       ('Tökmag (szárított)', 30.23, 559.00, NULL, 9, 1546.00, false),
       ('Törökmogyoró (nyers)', 14.95, 628.00, NULL, 9, 663.00, false),
       ('Kesudió (nyers)', 18.22, 553.00, NULL, 9, 951.00, false),
       ('Pisztácia (nyers)', 20.16, 560.00, NULL, 9, 1092.00, false),
       ('Szezámmag (hántolt, szárított)', 20.45, 631.00, NULL, 9, 940.00, false),
       ('Mák (szárított)', 17.99, 525.00, NULL, 9, 758.00, false),

       ('Napraforgó étolaj', 0.00, 884.00, NULL, 10, 0.00, false),
       ('Olívaolaj', 0.00, 884.00, NULL, 10, 0.00, false),
       ('Sertészsír', 0.00, 902.00, NULL, 10, 0.00, false),

       ('Kristálycukor', 0.00, 387.00, NULL, 11, 0.00, false),
       ('Méz', 0.30, 304.00, NULL, 11, 8.00, false),
       ('Étcsokoládé (70-85% kakaó)', 7.79, 598.00, NULL, 11, 382.00, false),
       ('Tejcsokoládé', 7.65, 535.00, NULL, 11, 365.00, false),

       ('Feketekávé (főzött, csapvízzel)', 0.12, 1.00, NULL, 12, 3.00, false),
       ('Fekete tea (főzött, filteres/leveles)', 0.00, 1.00, NULL, 12, 0.00, false),
       ('Narancslé (100%-os, friss)', 0.70, 45.00, NULL, 12, 9.00, false);

-- changeset Patai Zoltan:update-default-food-macros
-- Populates macronutrient values (per 100g; sodium in mg, other macros in g) for default foods by food_id
-- rollback UPDATE food SET fat = NULL, saturated_fat = NULL, carbohydrates = NULL, sugars = NULL, fiber = NULL, salt = NULL, sodium = NULL WHERE food_id BETWEEN 1 AND 130;
UPDATE food SET fat = 0.17, saturated_fat = 0.03, carbohydrates = 13.81, sugars = 10.39, fiber = 2.40, salt = 0.00, sodium = 1.00 WHERE food_id = 1;
UPDATE food SET fat = 0.14, saturated_fat = 0.02, carbohydrates = 15.23, sugars = 9.75, fiber = 3.10, salt = 0.00, sodium = 1.00 WHERE food_id = 2;
UPDATE food SET fat = 0.33, saturated_fat = 0.11, carbohydrates = 22.84, sugars = 12.23, fiber = 2.60, salt = 0.00, sodium = 1.00 WHERE food_id = 3;
UPDATE food SET fat = 0.12, saturated_fat = 0.02, carbohydrates = 11.75, sugars = 9.35, fiber = 2.40, salt = 0.00, sodium = 0.00 WHERE food_id = 4;
UPDATE food SET fat = 0.30, saturated_fat = 0.04, carbohydrates = 9.32, sugars = 2.50, fiber = 2.80, salt = 0.01, sodium = 2.00 WHERE food_id = 5;
UPDATE food SET fat = 0.30, saturated_fat = 0.02, carbohydrates = 7.68, sugars = 4.89, fiber = 2.00, salt = 0.00, sodium = 1.00 WHERE food_id = 6;
UPDATE food SET fat = 0.65, saturated_fat = 0.02, carbohydrates = 11.94, sugars = 4.42, fiber = 6.50, salt = 0.00, sodium = 1.00 WHERE food_id = 7;
UPDATE food SET fat = 0.25, saturated_fat = 0.02, carbohydrates = 9.54, sugars = 8.39, fiber = 1.50, salt = 0.00, sodium = 0.00 WHERE food_id = 8;
UPDATE food SET fat = 0.39, saturated_fat = 0.03, carbohydrates = 11.12, sugars = 9.24, fiber = 2.00, salt = 0.00, sodium = 1.00 WHERE food_id = 9;
UPDATE food SET fat = 0.28, saturated_fat = 0.02, carbohydrates = 11.42, sugars = 9.92, fiber = 1.40, salt = 0.00, sodium = 0.00 WHERE food_id = 10;
UPDATE food SET fat = 0.15, saturated_fat = 0.02, carbohydrates = 7.55, sugars = 6.20, fiber = 0.40, salt = 0.00, sodium = 1.00 WHERE food_id = 11;
UPDATE food SET fat = 0.19, saturated_fat = 0.05, carbohydrates = 8.16, sugars = 7.86, fiber = 0.90, salt = 0.04, sodium = 16.00 WHERE food_id = 12;
UPDATE food SET fat = 0.16, saturated_fat = 0.05, carbohydrates = 18.10, sugars = 15.48, fiber = 0.90, salt = 0.01, sodium = 2.00 WHERE food_id = 13;
UPDATE food SET fat = 0.52, saturated_fat = 0.03, carbohydrates = 14.66, sugars = 8.99, fiber = 3.00, salt = 0.01, sodium = 3.00 WHERE food_id = 14;
UPDATE food SET fat = 0.12, saturated_fat = 0.01, carbohydrates = 13.12, sugars = 9.85, fiber = 1.40, salt = 0.00, sodium = 1.00 WHERE food_id = 15;
UPDATE food SET fat = 0.30, saturated_fat = 0.07, carbohydrates = 12.18, sugars = 8.49, fiber = 1.60, salt = 0.01, sodium = 3.00 WHERE food_id = 16;
UPDATE food SET fat = 0.20, saturated_fat = 0.04, carbohydrates = 16.01, sugars = 12.82, fiber = 2.10, salt = 0.00, sodium = 0.00 WHERE food_id = 17;
UPDATE food SET fat = 0.33, saturated_fat = 0.03, carbohydrates = 14.49, sugars = 9.96, fiber = 2.40, salt = 0.00, sodium = 1.00 WHERE food_id = 18;
UPDATE food SET fat = 0.14, saturated_fat = 0.02, carbohydrates = 10.66, sugars = 6.89, fiber = 1.60, salt = 0.00, sodium = 0.00 WHERE food_id = 19;
UPDATE food SET fat = 14.66, saturated_fat = 2.13, carbohydrates = 8.53, sugars = 0.66, fiber = 6.70, salt = 0.02, sodium = 7.00 WHERE food_id = 20;
UPDATE food SET fat = 0.38, saturated_fat = 0.09, carbohydrates = 63.88, sugars = 38.13, fiber = 7.10, salt = 0.01, sodium = 2.00 WHERE food_id = 21;
UPDATE food SET fat = 0.15, saturated_fat = 0.03, carbohydrates = 74.97, sugars = 66.47, fiber = 6.70, salt = 0.00, sodium = 1.00 WHERE food_id = 22;
UPDATE food SET fat = 0.30, saturated_fat = 0.06, carbohydrates = 19.18, sugars = 16.26, fiber = 2.90, salt = 0.00, sodium = 1.00 WHERE food_id = 23;

UPDATE food SET fat = 0.09, saturated_fat = 0.03, carbohydrates = 17.49, sugars = 0.82, fiber = 2.10, salt = 0.02, sodium = 6.00 WHERE food_id = 24;
UPDATE food SET fat = 0.24, saturated_fat = 0.04, carbohydrates = 9.58, sugars = 4.74, fiber = 2.80, salt = 0.17, sodium = 69.00 WHERE food_id = 25;
UPDATE food SET fat = 0.10, saturated_fat = 0.03, carbohydrates = 5.80, sugars = 3.20, fiber = 2.50, salt = 0.05, sodium = 18.00 WHERE food_id = 26;
UPDATE food SET fat = 0.30, saturated_fat = 0.06, carbohydrates = 8.95, sugars = 2.20, fiber = 3.80, salt = 0.06, sodium = 25.00 WHERE food_id = 27;
UPDATE food SET fat = 0.28, saturated_fat = 0.13, carbohydrates = 4.97, sugars = 1.91, fiber = 2.00, salt = 0.08, sodium = 30.00 WHERE food_id = 28;
UPDATE food SET fat = 0.37, saturated_fat = 0.04, carbohydrates = 6.64, sugars = 1.70, fiber = 2.60, salt = 0.08, sodium = 33.00 WHERE food_id = 29;
UPDATE food SET fat = 0.20, saturated_fat = 0.03, carbohydrates = 3.89, sugars = 2.63, fiber = 1.20, salt = 0.01, sodium = 5.00 WHERE food_id = 30;
UPDATE food SET fat = 0.17, saturated_fat = 0.06, carbohydrates = 4.64, sugars = 2.40, fiber = 1.70, salt = 0.01, sodium = 3.00 WHERE food_id = 31;
UPDATE food SET fat = 0.30, saturated_fat = 0.03, carbohydrates = 6.03, sugars = 4.20, fiber = 2.10, salt = 0.01, sodium = 4.00 WHERE food_id = 32;
UPDATE food SET fat = 0.16, saturated_fat = 0.01, carbohydrates = 2.16, sugars = 1.38, fiber = 0.70, salt = 0.01, sodium = 2.00 WHERE food_id = 33;
UPDATE food SET fat = 0.10, saturated_fat = 0.04, carbohydrates = 9.34, sugars = 4.24, fiber = 1.70, salt = 0.01, sodium = 4.00 WHERE food_id = 34;
UPDATE food SET fat = 0.50, saturated_fat = 0.09, carbohydrates = 33.06, sugars = 1.00, fiber = 2.10, salt = 0.04, sodium = 17.00 WHERE food_id = 35;
UPDATE food SET fat = 0.32, saturated_fat = 0.08, carbohydrates = 3.11, sugars = 2.50, fiber = 1.00, salt = 0.02, sodium = 8.00 WHERE food_id = 36;
UPDATE food SET fat = 0.18, saturated_fat = 0.03, carbohydrates = 5.88, sugars = 3.53, fiber = 3.00, salt = 0.01, sodium = 2.00 WHERE food_id = 37;
UPDATE food SET fat = 0.39, saturated_fat = 0.06, carbohydrates = 3.63, sugars = 0.42, fiber = 2.20, salt = 0.20, sodium = 79.00 WHERE food_id = 38;
UPDATE food SET fat = 0.15, saturated_fat = 0.02, carbohydrates = 2.87, sugars = 0.78, fiber = 1.30, salt = 0.07, sodium = 28.00 WHERE food_id = 39;
UPDATE food SET fat = 0.17, saturated_fat = 0.03, carbohydrates = 9.56, sugars = 6.76, fiber = 2.80, salt = 0.20, sodium = 78.00 WHERE food_id = 40;
UPDATE food SET fat = 0.10, saturated_fat = 0.03, carbohydrates = 3.40, sugars = 1.86, fiber = 1.60, salt = 0.10, sodium = 39.00 WHERE food_id = 41;
UPDATE food SET fat = 0.34, saturated_fat = 0.05, carbohydrates = 3.26, sugars = 1.98, fiber = 1.00, salt = 0.01, sodium = 5.00 WHERE food_id = 42;
UPDATE food SET fat = 1.18, saturated_fat = 0.18, carbohydrates = 19.02, sugars = 3.22, fiber = 2.70, salt = 0.04, sodium = 15.00 WHERE food_id = 43;
UPDATE food SET fat = 0.17, saturated_fat = 0.04, carbohydrates = 2.97, sugars = 1.34, fiber = 1.60, salt = 0.20, sodium = 80.00 WHERE food_id = 44;
UPDATE food SET fat = 0.79, saturated_fat = 0.13, carbohydrates = 6.33, sugars = 0.85, fiber = 3.30, salt = 0.14, sodium = 56.00 WHERE food_id = 45;
UPDATE food SET fat = 0.30, saturated_fat = 0.04, carbohydrates = 14.15, sugars = 3.90, fiber = 1.80, salt = 0.05, sodium = 20.00 WHERE food_id = 46;
UPDATE food SET fat = 0.14, saturated_fat = 0.02, carbohydrates = 2.97, sugars = 1.97, fiber = 1.20, salt = 0.03, sodium = 10.00 WHERE food_id = 47;
UPDATE food SET fat = 0.30, saturated_fat = 0.04, carbohydrates = 3.29, sugars = 1.19, fiber = 2.10, salt = 0.02, sodium = 8.00 WHERE food_id = 48;
UPDATE food SET fat = 0.12, saturated_fat = 0.04, carbohydrates = 3.88, sugars = 1.88, fiber = 2.10, salt = 0.01, sodium = 2.00 WHERE food_id = 49;
UPDATE food SET fat = 0.10, saturated_fat = 0.05, carbohydrates = 6.50, sugars = 2.76, fiber = 0.50, salt = 0.00, sodium = 1.00 WHERE food_id = 50;
UPDATE food SET fat = 0.32, saturated_fat = 0.08, carbohydrates = 3.11, sugars = 2.50, fiber = 1.00, salt = 0.02, sodium = 8.00 WHERE food_id = 51;
UPDATE food SET fat = 0.16, saturated_fat = 0.02, carbohydrates = 7.37, sugars = 3.83, fiber = 2.10, salt = 0.07, sodium = 27.00 WHERE food_id = 52;
UPDATE food SET fat = 0.22, saturated_fat = 0.05, carbohydrates = 6.97, sugars = 3.26, fiber = 2.70, salt = 0.02, sodium = 6.00 WHERE food_id = 53;
UPDATE food SET fat = 0.10, saturated_fat = 0.02, carbohydrates = 4.30, sugars = 1.72, fiber = 0.60, salt = 0.02, sodium = 6.00 WHERE food_id = 54;

UPDATE food SET fat = 0.98, saturated_fat = 0.16, carbohydrates = 76.31, sugars = 0.27, fiber = 2.70, salt = 0.01, sodium = 2.00 WHERE food_id = 55;
UPDATE food SET fat = 2.50, saturated_fat = 0.43, carbohydrates = 71.97, sugars = 0.41, fiber = 10.70, salt = 0.01, sodium = 2.00 WHERE food_id = 56;
UPDATE food SET fat = 3.29, saturated_fat = 0.69, carbohydrates = 49.42, sugars = 5.67, fiber = 2.70, salt = 1.23, sodium = 490.00 WHERE food_id = 57;
UPDATE food SET fat = 3.50, saturated_fat = 0.72, carbohydrates = 42.71, sugars = 4.34, fiber = 6.00, salt = 1.13, sodium = 450.00 WHERE food_id = 58;
UPDATE food SET fat = 3.30, saturated_fat = 0.63, carbohydrates = 48.30, sugars = 3.85, fiber = 5.80, salt = 1.51, sodium = 603.00 WHERE food_id = 59;
UPDATE food SET fat = 0.58, saturated_fat = 0.16, carbohydrates = 79.34, sugars = 0.12, fiber = 1.30, salt = 0.00, sodium = 1.00 WHERE food_id = 60;
UPDATE food SET fat = 3.20, saturated_fat = 0.64, carbohydrates = 76.25, sugars = 0.66, fiber = 3.60, salt = 0.01, sodium = 5.00 WHERE food_id = 61;
UPDATE food SET fat = 1.51, saturated_fat = 0.28, carbohydrates = 74.67, sugars = 2.67, fiber = 3.20, salt = 0.02, sodium = 6.00 WHERE food_id = 62;
UPDATE food SET fat = 6.90, saturated_fat = 1.22, carbohydrates = 66.27, sugars = 0.99, fiber = 10.60, salt = 0.01, sodium = 2.00 WHERE food_id = 63;
UPDATE food SET fat = 3.59, saturated_fat = 0.51, carbohydrates = 76.89, sugars = 0.64, fiber = 7.30, salt = 0.09, sodium = 35.00 WHERE food_id = 64;
UPDATE food SET fat = 0.64, saturated_fat = 0.12, carbohydrates = 77.43, sugars = 0.10, fiber = 5.00, salt = 0.03, sodium = 10.00 WHERE food_id = 65;
UPDATE food SET fat = 1.16, saturated_fat = 0.24, carbohydrates = 77.72, sugars = 0.80, fiber = 15.60, salt = 0.02, sodium = 9.00 WHERE food_id = 66;
UPDATE food SET fat = 4.22, saturated_fat = 0.72, carbohydrates = 72.85, sugars = 0.13, fiber = 8.50, salt = 0.01, sodium = 5.00 WHERE food_id = 67;
UPDATE food SET fat = 3.10, saturated_fat = 0.68, carbohydrates = 70.59, sugars = 2.60, fiber = 10.00, salt = 0.03, sodium = 11.00 WHERE food_id = 68;
UPDATE food SET fat = 1.20, saturated_fat = 0.17, carbohydrates = 55.70, sugars = 1.30, fiber = 2.20, salt = 1.34, sodium = 536.00 WHERE food_id = 69;

UPDATE food SET fat = 3.25, saturated_fat = 1.87, carbohydrates = 4.80, sugars = 4.80, fiber = 0.00, salt = 0.11, sodium = 43.00 WHERE food_id = 70;
UPDATE food SET fat = 1.98, saturated_fat = 1.26, carbohydrates = 4.80, sugars = 4.80, fiber = 0.00, salt = 0.12, sodium = 47.00 WHERE food_id = 71;
UPDATE food SET fat = 3.25, saturated_fat = 2.10, carbohydrates = 4.66, sugars = 4.66, fiber = 0.00, salt = 0.12, sodium = 46.00 WHERE food_id = 72;
UPDATE food SET fat = 4.30, saturated_fat = 1.72, carbohydrates = 3.38, sugars = 2.67, fiber = 0.00, salt = 0.91, sodium = 364.00 WHERE food_id = 73;
UPDATE food SET fat = 27.44, saturated_fat = 17.61, carbohydrates = 2.22, sugars = 2.22, fiber = 0.00, salt = 2.05, sodium = 819.00 WHERE food_id = 74;
UPDATE food SET fat = 33.14, saturated_fat = 21.09, carbohydrates = 1.28, sugars = 0.52, fiber = 0.00, salt = 1.55, sodium = 621.00 WHERE food_id = 75;
UPDATE food SET fat = 22.35, saturated_fat = 13.15, carbohydrates = 2.19, sugars = 1.03, fiber = 0.00, salt = 1.57, sodium = 627.00 WHERE food_id = 76;
UPDATE food SET fat = 19.35, saturated_fat = 10.14, carbohydrates = 4.63, sugars = 3.41, fiber = 0.00, salt = 0.08, sodium = 31.00 WHERE food_id = 77;
UPDATE food SET fat = 81.11, saturated_fat = 51.37, carbohydrates = 0.06, sugars = 0.06, fiber = 0.00, salt = 0.03, sodium = 11.00 WHERE food_id = 78;
UPDATE food SET fat = 27.84, saturated_fat = 15.37, carbohydrates = 13.91, sugars = 0.07, fiber = 0.00, salt = 4.51, sodium = 1804.00 WHERE food_id = 79;
UPDATE food SET fat = 21.50, saturated_fat = 13.30, carbohydrates = 3.88, sugars = 3.88, fiber = 0.00, salt = 2.79, sodium = 1116.00 WHERE food_id = 80;
UPDATE food SET fat = 27.44, saturated_fat = 17.61, carbohydrates = 2.22, sugars = 2.22, fiber = 0.00, salt = 2.05, sodium = 819.00 WHERE food_id = 81;
UPDATE food SET fat = 36.08, saturated_fat = 23.03, carbohydrates = 2.74, sugars = 2.74, fiber = 0.00, salt = 0.07, sodium = 27.00 WHERE food_id = 82;

UPDATE food SET fat = 9.51, saturated_fat = 3.13, carbohydrates = 0.72, sugars = 0.37, fiber = 0.00, salt = 0.36, sodium = 142.00 WHERE food_id = 83;
UPDATE food SET fat = 0.17, saturated_fat = 0.00, carbohydrates = 0.73, sugars = 0.71, fiber = 0.00, salt = 0.42, sodium = 166.00 WHERE food_id = 84;
UPDATE food SET fat = 26.54, saturated_fat = 9.55, carbohydrates = 3.59, sugars = 0.56, fiber = 0.00, salt = 0.12, sodium = 48.00 WHERE food_id = 85;

UPDATE food SET fat = 2.62, saturated_fat = 0.56, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.11, sodium = 45.00 WHERE food_id = 86;
UPDATE food SET fat = 4.13, saturated_fat = 1.07, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.24, sodium = 95.00 WHERE food_id = 87;
UPDATE food SET fat = 1.48, saturated_fat = 0.39, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.25, sodium = 99.00 WHERE food_id = 88;
UPDATE food SET fat = 17.79, saturated_fat = 6.13, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.18, sodium = 71.00 WHERE food_id = 89;
UPDATE food SET fat = 5.66, saturated_fat = 1.98, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.14, sodium = 56.00 WHERE food_id = 90;
UPDATE food SET fat = 5.95, saturated_fat = 2.38, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.17, sodium = 68.00 WHERE food_id = 91;
UPDATE food SET fat = 5.05, saturated_fat = 1.78, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.15, sodium = 59.00 WHERE food_id = 92;
UPDATE food SET fat = 20.00, saturated_fat = 7.58, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.17, sodium = 66.00 WHERE food_id = 93;
UPDATE food SET fat = 39.34, saturated_fat = 13.22, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.16, sodium = 63.00 WHERE food_id = 94;
UPDATE food SET fat = 6.67, saturated_fat = 1.78, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.18, sodium = 72.00 WHERE food_id = 95;
UPDATE food SET fat = 23.41, saturated_fat = 10.19, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.15, sodium = 59.00 WHERE food_id = 96;

UPDATE food SET fat = 5.60, saturated_fat = 1.08, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.12, sodium = 49.00 WHERE food_id = 97;
UPDATE food SET fat = 13.42, saturated_fat = 3.05, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.15, sodium = 59.00 WHERE food_id = 98;
UPDATE food SET fat = 0.49, saturated_fat = 0.14, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.11, sodium = 45.00 WHERE food_id = 99;
UPDATE food SET fat = 0.67, saturated_fat = 0.13, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.14, sodium = 54.00 WHERE food_id = 100;
UPDATE food SET fat = 1.01, saturated_fat = 0.29, carbohydrates = 0.91, sugars = 0.00, fiber = 0.00, salt = 1.42, sodium = 566.00 WHERE food_id = 101;
UPDATE food SET fat = 8.46, saturated_fat = 1.47, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.17, sodium = 67.00 WHERE food_id = 102;
UPDATE food SET fat = 9.04, saturated_fat = 2.04, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.23, sodium = 90.00 WHERE food_id = 103;

UPDATE food SET fat = 1.06, saturated_fat = 0.16, carbohydrates = 60.08, sugars = 2.03, fiber = 30.50, salt = 0.02, sodium = 6.00 WHERE food_id = 104;
UPDATE food SET fat = 0.85, saturated_fat = 0.22, carbohydrates = 60.27, sugars = 2.11, fiber = 15.20, salt = 0.04, sodium = 16.00 WHERE food_id = 105;
UPDATE food SET fat = 6.04, saturated_fat = 0.63, carbohydrates = 60.65, sugars = 10.70, fiber = 17.40, salt = 0.06, sodium = 24.00 WHERE food_id = 106;
UPDATE food SET fat = 1.16, saturated_fat = 0.16, carbohydrates = 60.37, sugars = 8.00, fiber = 25.50, salt = 0.04, sodium = 15.00 WHERE food_id = 107;
UPDATE food SET fat = 0.40, saturated_fat = 0.07, carbohydrates = 14.45, sugars = 5.67, fiber = 5.70, salt = 0.01, sodium = 5.00 WHERE food_id = 108;
UPDATE food SET fat = 19.94, saturated_fat = 2.88, carbohydrates = 30.16, sugars = 7.33, fiber = 9.30, salt = 0.01, sodium = 2.00 WHERE food_id = 109;
UPDATE food SET fat = 1.06, saturated_fat = 0.15, carbohydrates = 61.29, sugars = 2.10, fiber = 15.20, salt = 0.03, sodium = 12.00 WHERE food_id = 110;

UPDATE food SET fat = 65.21, saturated_fat = 6.13, carbohydrates = 13.71, sugars = 2.61, fiber = 6.70, salt = 0.01, sodium = 2.00 WHERE food_id = 111;
UPDATE food SET fat = 49.24, saturated_fat = 6.28, carbohydrates = 16.13, sugars = 4.72, fiber = 8.50, salt = 0.05, sodium = 18.00 WHERE food_id = 112;
UPDATE food SET fat = 49.93, saturated_fat = 3.80, carbohydrates = 21.55, sugars = 4.35, fiber = 12.50, salt = 0.00, sodium = 1.00 WHERE food_id = 113;
UPDATE food SET fat = 51.46, saturated_fat = 4.46, carbohydrates = 20.00, sugars = 2.62, fiber = 8.60, salt = 0.02, sodium = 9.00 WHERE food_id = 114;
UPDATE food SET fat = 49.05, saturated_fat = 8.66, carbohydrates = 10.71, sugars = 1.40, fiber = 6.00, salt = 0.02, sodium = 7.00 WHERE food_id = 115;
UPDATE food SET fat = 60.75, saturated_fat = 4.46, carbohydrates = 16.70, sugars = 4.34, fiber = 9.70, salt = 0.00, sodium = 0.00 WHERE food_id = 116;
UPDATE food SET fat = 43.85, saturated_fat = 7.78, carbohydrates = 30.19, sugars = 5.91, fiber = 3.30, salt = 0.03, sodium = 12.00 WHERE food_id = 117;
UPDATE food SET fat = 45.32, saturated_fat = 5.91, carbohydrates = 27.17, sugars = 7.66, fiber = 10.60, salt = 0.00, sodium = 1.00 WHERE food_id = 118;
UPDATE food SET fat = 61.21, saturated_fat = 8.57, carbohydrates = 11.73, sugars = 0.48, fiber = 11.60, salt = 0.10, sodium = 39.00 WHERE food_id = 119;
UPDATE food SET fat = 41.56, saturated_fat = 4.52, carbohydrates = 28.13, sugars = 2.99, fiber = 19.50, salt = 0.07, sodium = 26.00 WHERE food_id = 120;

UPDATE food SET fat = 100.00, saturated_fat = 10.30, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.00, sodium = 0.00 WHERE food_id = 121;
UPDATE food SET fat = 100.00, saturated_fat = 13.81, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.01, sodium = 2.00 WHERE food_id = 122;
UPDATE food SET fat = 100.00, saturated_fat = 39.20, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.00, sodium = 0.00 WHERE food_id = 123;

UPDATE food SET fat = 0.00, saturated_fat = 0.00, carbohydrates = 99.98, sugars = 99.80, fiber = 0.00, salt = 0.00, sodium = 1.00 WHERE food_id = 124;
UPDATE food SET fat = 0.00, saturated_fat = 0.00, carbohydrates = 82.40, sugars = 82.12, fiber = 0.20, salt = 0.01, sodium = 4.00 WHERE food_id = 125;
UPDATE food SET fat = 42.63, saturated_fat = 24.49, carbohydrates = 45.90, sugars = 23.99, fiber = 10.90, salt = 0.05, sodium = 20.00 WHERE food_id = 126;
UPDATE food SET fat = 29.66, saturated_fat = 18.48, carbohydrates = 59.40, sugars = 51.50, fiber = 3.40, salt = 0.20, sodium = 79.00 WHERE food_id = 127;

UPDATE food SET fat = 0.02, saturated_fat = 0.00, carbohydrates = 0.00, sugars = 0.00, fiber = 0.00, salt = 0.01, sodium = 2.00 WHERE food_id = 128;
UPDATE food SET fat = 0.00, saturated_fat = 0.00, carbohydrates = 0.30, sugars = 0.00, fiber = 0.00, salt = 0.01, sodium = 3.00 WHERE food_id = 129;
UPDATE food SET fat = 0.20, saturated_fat = 0.02, carbohydrates = 10.40, sugars = 8.40, fiber = 0.20, salt = 0.00, sodium = 1.00 WHERE food_id = 130;
