-- Insert Categories
INSERT INTO categories (name, description, icon)
VALUES
('Trepadora', 'Plantas que se adhieren o se deslizan sobre superficies. Ideales para paredes y estantes.', ''),
('Suculenta', 'Plantas con hojas gruesas que almacenan agua. Muy resistentes y requieren poco riego.', ''),
('Arbol', 'Plantas de interior de tamano grande que funcionan como plantas de piso.', ''),
('Hoja decorativa', 'Plantas con hojas vistosas y patterned. Se cultivan principalmente por su follaje.', '');

-- Insert Plants
INSERT INTO plants (name, scientific_name, category_id, light_requirement, watering_frequency, humidity_requirement, description, toxicity_level, image_url)
VALUES
('Monstera Deliciosa', 'Epipremnum pinnatum', 1, 'Luz indirecta', 'Una vez por semana', 'Media', 'Planta trepadora con hojas grandes y agujeros caracteristicos. Muy popular como planta de interior por su aspecto exotico y facil mantenimiento.', 'Levemente toxica', 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQ82-_rhfp802qBpoAd1aK9lGhC_Jmagb8rJs4gvfyBz1Lj5rvLpXEPZhnZZZ1t1MXtN9rGVrplNDK3m4RJsVTIjqBu5UKyQkmGlAx_Ohs&s=10'),

('Pothos', 'Epipremnum aureum', 1, 'Luz indirecta', 'Una vez por semana', 'Media', 'Planta trepadora perfecta para principiantes. Crece rapidamente y puede adaptarse a diferentes condiciones de luz. Hojas verdes o variegadas.', 'Toxica para mascotas', 'https://www.inkbird.com/cdn/shop/articles/pothos-plant-care_74b75b4e-7f00-4c8d-b4fe-5094fdb75d45.jpg?v=1764574719'),

('Sansevieria', 'Sansevieria trifasciata', 2, 'Luz variable', 'Cada 3-4 semanas', 'Baja', 'Planta resistente y de crecimiento lento. Tolera muy bien la sequedad y es practicamente indestructible. Ideal para espacios con poca luz.', 'Ligeramente toxica', 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQfV3TLziylW8lk7hD1kbnTIQHjsClkoH_IHw&s'),

('Ficus Elastica', 'Ficus elastica', 3, 'Luz indirecta brillante', 'Una vez por semana', 'Media', 'Arbol de interior con hojas grandes y coriáceas de color verde oscuro o rojo. Crece rapidamente si tiene suficiente luz. Requiere espacio.', 'Levemente toxica', 'https://viveroflorecer.com/cdn/shop/files/ficus-elastica-black-knight-709958.jpg?v=1749661258&width=1946'),

('Calathea', 'Calathea ornata', 4, 'Luz indirecta', 'Mantener suelo humedo', 'Alta', 'Planta de hojas patterned muy decorativas. Requiere humedad constante. Hojas se cierran por la noche en movimiento de rezo. Exigente pero hermosa.', 'No toxica', 'https://thursd.com/storage/media/101872/Man-wit-a-Calathea-plant-with-huge-leaves.jpg'),

('Aloe Vera', 'Aloe barbadensis', 2, 'Luz directa', 'Cada 3 semanas', 'Baja', 'Suculenta medicinal con propiedades curativas. Requiere muy poco agua y mucha luz. Perfecta para lugares secos y soleados. Muy resistente.', 'No toxica', 'https://www.lanzaloe.com/media/magefan_blog/AloeVera_planta_saludable_lanzaloe.jpg');

-- Insert Care Tips for Monstera Deliciosa
INSERT INTO care_tips (title, description, season, plant_id)
VALUES
('Riego regular', 'Riega la Monstera una vez por semana durante primavera y verano. En invierno, reduce la frecuencia a cada 10-14 dias. Deja que el suelo se seque entre riegos.', 'Primavera', 1),
('Luz indirecta', 'Evita la luz directa del sol que puede quemar las hojas. Coloca la planta cerca de una ventana con luz filtrada. Rota la maceta cada 2 semanas para un crecimiento uniforme.', 'Verano', 1),
('Limpieza de hojas', 'Limpia las hojas cada 15 dias con un paño humedo. Esto mejora la fotosintesis y elimina el polvo. Mantiene la planta saludable y mas hermosa.', 'Primavera', 1);

-- Insert Care Tips for Pothos
INSERT INTO care_tips (title, description, season, plant_id)
VALUES
('Riego flexible', 'El Pothos es muy tolerante. Riega cuando el suelo este seco al tacto. Una vez por semana es generalmente suficiente. Tolera sequedad mejor que encharcamiento.', 'Verano', 2),
('Soporta baja luz', 'Aunque prefiere luz indirecta, el Pothos sobrevive en espacios con poca luz. Colocado en oficinas o banos sin mucha luz funcionara bien.', 'Otono', 2),
('Propagar facilmente', 'El Pothos se propaga muy facilmente cortando tallos de 5-10 cm y poniendolos en agua. Las raices aparecen en 1-2 semanas. Luego trasplanta a maceta.', 'Primavera', 2);

-- Insert Care Tips for Sansevieria
INSERT INTO care_tips (title, description, season, plant_id)
VALUES
('Riego minimo', 'Deja que el suelo se seque completamente entre riegos. En invierno riega cada 4-6 semanas. El principal problema es el exceso de agua que causa pudricion.', 'Invierno', 3),
('Luz variable', 'La Sansevieria tolera desde luz muy baja hasta directa. Aunque crece mas lentamente con poca luz, es una de las pocas plantas que sobreviven en sombra.', 'Verano', 3),
('Purificadora de aire', 'Esta planta es excelente para purificar el aire. Emite oxigeno durante la noche. Ideal para dormitorios. Muy resistente a enfermedades y plagas.', 'Primavera', 3);

-- Insert Care Tips for Ficus Elastica
INSERT INTO care_tips (title, description, season, plant_id)
VALUES
('Luz abundante', 'El Ficus necesita mucha luz indirecta brillante para crecer bien. Coloca en un lugar con mucha claridad. Sin suficiente luz, el crecimiento se ralentiza.', 'Primavera', 4),
('Riego moderado', 'Riega cuando el suelo este seco en la superficie. Reduce el riego en invierno. Usa agua a temperatura ambiente. Asegura buen drenaje para evitar raices humedad.', 'Verano', 4),
('Fertilizante mensual', 'Durante la epoca de crecimiento (primavera y verano), fertiliza una vez al mes. Usa un fertilizante equilibrado. En invierno, no es necesario fertilizar.', 'Primavera', 4);

-- Insert Care Tips for Calathea
INSERT INTO care_tips (title, description, season, plant_id)
VALUES
('Humedad alta', 'La Calathea ama la humedad. Rocia las hojas regularmente con agua destilada. Usa un humidificador o coloca sobre piedras humedad. Mantén humedad del 60-80%.', 'Verano', 5),
('Agua destilada', 'Usa agua destilada o filtrada para riego. El agua del grifo puede dejar marcas en las hojas. Mantén el suelo constantemente humedo pero no encharcado.', 'Primavera', 5),
('Movimiento de rezo', 'Las hojas de Calathea se cierran por la noche (movimiento de rezo). Es normal y muestra que la planta esta sana. Abre nuevamente al amanecer.', 'Verano', 5);

-- Insert Care Tips for Aloe Vera
INSERT INTO care_tips (title, description, season, plant_id)
VALUES
('Mucha luz solar', 'El Aloe necesita luz directa del sol. Coloca en la ventana mas soleada. 6-8 horas de sol directo es ideal. Sin suficiente luz, se estira y debilita.', 'Verano', 6),
('Riego escaso', 'Riega profundamente pero deja secar completamente el suelo entre riegos. En invierno riega una vez al mes. El Aloe almacena agua, por lo que tolera sequedad.', 'Invierno', 6),
('Suelo drenante', 'Usa suelo especial para suculentas o cactus. Asegura que la maceta tenga agujero de drenaje. Un sustrato arenoso previene pudricion de raices por humedad.', 'Primavera', 6);
