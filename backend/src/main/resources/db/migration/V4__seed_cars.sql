-- Sample catalogue for development and demonstration: 15 cars with photos.
-- Prices are in US dollars. All cars start AVAILABLE; statuses change only through the sales flow.
-- Photos: Wikimedia Commons (https://commons.wikimedia.org), free licences (CC BY-SA and similar);
-- the author and licence of each photo are on its Commons file page.

-- 1. Toyota Camry
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('Toyota', 'Camry', 2021, 'SEDAN', 'PETROL', 'AUTOMATIC', '2.5 л, 209 к.с.', 45000, 'Білий', 28500.00,
            'Офіційний автомобіль, один власник, сервісна історія у дилера. Комплектація Prestige: шкіряний салон, підігрів і вентиляція передніх сидінь, камера заднього огляду, адаптивний круїз-контроль, система Toyota Safety Sense.',
            now() - interval '30 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/e/ef/Toyota_Camry_%28XV70%29_IMG_9081.jpg/1280px-Toyota_Camry_%28XV70%29_IMG_9081.jpg', 0),
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/3/3a/TOYOTA_CAMRY_%28XV70%29_China_%285%29.jpg/1280px-TOYOTA_CAMRY_%28XV70%29_China_%285%29.jpg', 1)
) AS photo (url, position);

-- 2. Toyota RAV4 Plug-in Hybrid
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('Toyota', 'RAV4 Plug-in Hybrid', 2022, 'SUV', 'HYBRID', 'AUTOMATIC', '2.5 PHEV, 306 к.с.', 30000, 'Червоний', 42900.00,
            'Підзаряджуваний гібрид: до 75 км лише на електротязі. Повний привід AWD-i, пакет GR Sport, панорамний дах, проєкційний дисплей, JBL-аудіосистема.',
            now() - interval '28 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/9/9f/Toyota_RAV4_Plug-in_Hybrid_GR_Sport_IMG_9891.jpg/1280px-Toyota_RAV4_Plug-in_Hybrid_GR_Sport_IMG_9891.jpg', 0),
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/e/e7/Toyota_RAV4_Plug-in_Hybrid_GR_Sport_IMG_9896.jpg/1280px-Toyota_RAV4_Plug-in_Hybrid_GR_Sport_IMG_9896.jpg', 1)
) AS photo (url, position);

-- 3. Volkswagen Golf
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('Volkswagen', 'Golf', 2018, 'HATCHBACK', 'PETROL', 'ROBOT', '1.4 TSI, 125 к.с.', 78000, 'Чорний', 15900.00,
            'Економічний міський хетчбек. Коробка DSG, клімат-контроль, парктроніки спереду і ззаду, мультимедіа з Apple CarPlay / Android Auto. Технічно справний, без ДТП.',
            now() - interval '26 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/7/77/Volkswagen_GOLF_VII_TSI_front.JPG/1280px-Volkswagen_GOLF_VII_TSI_front.JPG', 0),
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/8/81/Volkswagen_GOLF_VII_TSI_rear.JPG/1280px-Volkswagen_GOLF_VII_TSI_rear.JPG', 1)
) AS photo (url, position);

-- 4. Volkswagen Passat Variant
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('Volkswagen', 'Passat Variant', 2019, 'WAGON', 'DIESEL', 'ROBOT', '2.0 TDI, 190 к.с.', 98000, 'Сірий', 22500.00,
            'Місткий універсал у комплектації R-Line. Повний привід 4Motion, цифрова панель приладів Active Info Display, світлодіодні фари Matrix, електропривід багажника.',
            now() - interval '24 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/c/c2/Volkswagen_Passat_Variant_R-Line%2C_GIMS_2019%2C_Le_Grand-Saconnex_%28GIMS0201%29.jpg/1280px-Volkswagen_Passat_Variant_R-Line%2C_GIMS_2019%2C_Le_Grand-Saconnex_%28GIMS0201%29.jpg', 0),
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/0/0c/VW_Passat_Variant_R-Line_Edition_Genf_2019_1Y7A5396.jpg/1280px-VW_Passat_Variant_R-Line_Edition_Genf_2019_1Y7A5396.jpg', 1)
) AS photo (url, position);

-- 5. Skoda Octavia
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('Skoda', 'Octavia', 2021, 'SEDAN', 'PETROL', 'ROBOT', '1.5 TSI, 150 к.с.', 52000, 'Сірий', 21400.00,
            'Ліфтбек нового покоління в комплектації Style. Віртуальна панель приладів, 10-дюймова мультимедіа, тризонний клімат-контроль, підігрів керма.',
            now() - interval '22 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/2/2e/Skoda_Octavia_IV_1X7A6024.jpg/1280px-Skoda_Octavia_IV_1X7A6024.jpg', 0)
) AS photo (url, position);

-- 6. BMW X5
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('BMW', 'X5', 2020, 'SUV', 'DIESEL', 'AUTOMATIC', '3.0d xDrive, 286 к.с.', 76000, 'Білий', 58900.00,
            'Повнорозмірний кросовер у пакеті M Sport. Пневмопідвіска, панорамний дах, лазерні фари, аудіосистема Harman Kardon, асистент паркування. Обслуговувався у офіційного дилера.',
            now() - interval '20 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/2/24/BMW_X5_%28G05%29_China_%284%29.jpg/1280px-BMW_X5_%28G05%29_China_%284%29.jpg', 0),
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/f/ff/BMW_X5_%28G05%29_China_%2810%29.jpg/1280px-BMW_X5_%28G05%29_China_%2810%29.jpg', 1)
) AS photo (url, position);

-- 7. BMW 320i
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('BMW', '320i', 2020, 'SEDAN', 'PETROL', 'AUTOMATIC', '2.0, 184 к.с.', 64000, 'Темно-сірий', 31500.00,
            'Спортивний седан 3 серії (G20). Задній привід, 8-ступенева АКПП, пакет M Sport, світлодіодна оптика, навігація BMW Live Cockpit Professional.',
            now() - interval '18 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/5/5f/BMW_3_SERIES_SEDAN_%28G20%29_China.jpg/1280px-BMW_3_SERIES_SEDAN_%28G20%29_China.jpg', 0),
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/8/85/BMW_3_SERIES_SEDAN_%28G20%29_China_%282%29.jpg/1280px-BMW_3_SERIES_SEDAN_%28G20%29_China_%282%29.jpg', 1)
) AS photo (url, position);

-- 8. Audi A6 Avant
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('Audi', 'A6 Avant', 2020, 'WAGON', 'DIESEL', 'AUTOMATIC', '2.0 TDI, 204 к.с.', 88000, 'Синій', 36900.00,
            'Бізнес-універсал з повним приводом quattro. Віртуальний кокпіт, сенсорна мультимедіа MMI, адаптивний круїз-контроль, підігрів усіх сидінь.',
            now() - interval '16 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/8/8c/2024_Audi_A6_Avant_C8_IMG_0135.jpg/1280px-2024_Audi_A6_Avant_C8_IMG_0135.jpg', 0)
) AS photo (url, position);

-- 9. Mercedes-Benz E 220d
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('Mercedes-Benz', 'E 220d', 2019, 'SEDAN', 'DIESEL', 'AUTOMATIC', '2.0, 194 к.с.', 91000, 'Чорний', 37500.00,
            'Комфортний бізнес-седан E-класу (W213) у комплектації Avantgarde. Широкоформатний дисплей Widescreen Cockpit, шкіряний салон, пакет асистентів водія.',
            now() - interval '14 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/e/ef/Mercedes-Benz_W213_E-Class_Avantgarde_black_%281%29.jpg/1280px-Mercedes-Benz_W213_E-Class_Avantgarde_black_%281%29.jpg', 0),
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/4/4a/Mercedes-Benz_W213_E-Class_Avantgarde_black_%282%29.jpg/1280px-Mercedes-Benz_W213_E-Class_Avantgarde_black_%282%29.jpg', 1)
) AS photo (url, position);

-- 10. Tesla Model 3
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('Tesla', 'Model 3', 2024, 'SEDAN', 'ELECTRIC', 'AUTOMATIC', 'Long Range AWD, 82 кВт·год', 15000, 'Червоний', 38900.00,
            'Оновлена Model 3 (Highland). Запас ходу до 600 км (WLTP), повний привід, автопілот, скляний дах, вентиляція передніх сидінь, гарантія на батарею.',
            now() - interval '12 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/a/ab/Tesla_Model_3_%282023%29_Autofr%C3%BChling_Ulm_IMG_9282.jpg/1280px-Tesla_Model_3_%282023%29_Autofr%C3%BChling_Ulm_IMG_9282.jpg', 0)
) AS photo (url, position);

-- 11. Hyundai Tucson
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('Hyundai', 'Tucson', 2022, 'SUV', 'PETROL', 'AUTOMATIC', '1.6 T-GDi, 180 к.с.', 28000, 'Білий', 31900.00,
            'Кросовер нового покоління (NX4). Повний привід HTRAC, цифрова панель приладів, бездротова зарядка, камери кругового огляду, гарантія виробника.',
            now() - interval '10 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/f/f1/Hyundai_Tucson_%28NX4%29_1X7A0424.jpg/1280px-Hyundai_Tucson_%28NX4%29_1X7A0424.jpg', 0),
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/3/37/Hyundai_Tucson_%28NX4%2C_SWB%29_IMG_9135.jpg/1280px-Hyundai_Tucson_%28NX4%2C_SWB%29_IMG_9135.jpg', 1)
) AS photo (url, position);

-- 12. Kia Sportage
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('Kia', 'Sportage', 2019, 'SUV', 'DIESEL', 'AUTOMATIC', '1.6 CRDi, 136 к.с.', 67000, 'Сріблястий', 21900.00,
            'Надійний сімейний кросовер. Клімат-контроль, підігрів сидінь і керма, камера заднього огляду, сервісна книжка.',
            now() - interval '8 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/b/ba/00_Kia_Sportage_%28QL%29_1.jpg/1280px-00_Kia_Sportage_%28QL%29_1.jpg', 0),
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/c/cf/00_Kia_Sportage_%28QL%29_2.jpg/1280px-00_Kia_Sportage_%28QL%29_2.jpg', 1)
) AS photo (url, position);

-- 13. Renault Duster
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('Renault', 'Duster', 2016, 'SUV', 'DIESEL', 'MANUAL', '1.5 dCi, 109 к.с.', 112000, 'Коричневий', 11500.00,
            'Невибагливий позашляховик з повним приводом 4x4. Високий кліренс, економічний дизель, кондиціонер. Чудовий варіант для доріг будь-якої якості.',
            now() - interval '6 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/7/74/Renault_Duster_Mexico.jpg/1280px-Renault_Duster_Mexico.jpg', 0)
) AS photo (url, position);

-- 14. Nissan Leaf
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('Nissan', 'Leaf', 2019, 'HATCHBACK', 'ELECTRIC', 'AUTOMATIC', '40 кВт·год, 150 к.с.', 61000, 'Темно-синій', 16500.00,
            'Електромобіль другого покоління. Реальний запас ходу 220–250 км, стан батареї 11 з 12 поділок, функція e-Pedal, підігрів сидінь і керма.',
            now() - interval '4 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/b/ba/Nissan_Leaf_%28ZE1%29_DSC_7099.jpg/1280px-Nissan_Leaf_%28ZE1%29_DSC_7099.jpg', 0),
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/d/da/Nissan_Leaf_%28ZE1%29_DSC_7100.jpg/1280px-Nissan_Leaf_%28ZE1%29_DSC_7100.jpg', 1)
) AS photo (url, position);

-- 15. Ford Mustang
WITH car AS (
    INSERT INTO cars (brand, model, year, body_type, fuel_type, transmission, engine, mileage, color, price, description, created_at)
    VALUES ('Ford', 'Mustang', 2018, 'COUPE', 'PETROL', 'AUTOMATIC', '5.0 V8, 450 к.с.', 42000, 'Жовтий', 35900.00,
            'Легендарний масл-кар у версії GT. 10-ступенева АКПП, режими водіння, вихлопна система з активними заслінками, цифрова панель приладів.',
            now() - interval '2 days')
    RETURNING id
)
INSERT INTO car_photos (car_id, url, position)
SELECT car.id, photo.url, photo.position
FROM car, (VALUES
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/5/5d/2018_Ford_Mustang_GT_5.0_Front.jpg/1280px-2018_Ford_Mustang_GT_5.0_Front.jpg', 0),
    ('https://upload.wikimedia.org/wikipedia/commons/thumb/b/b5/2018_Ford_Mustang_GT_5.0_Rear.jpg/1280px-2018_Ford_Mustang_GT_5.0_Rear.jpg', 1)
) AS photo (url, position);
