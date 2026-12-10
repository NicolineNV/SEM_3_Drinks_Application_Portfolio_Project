BEGIN;

-- 1. Move cocktails from the small families over into the big ones
UPDATE cocktail
SET cocktail_family_id = (SELECT id FROM cocktail_family WHERE name ='Ordinary Drink')
WHERE cocktail_family_id IN (
    SELECT id FROM cocktail_family
    WHERE name IN ('Homemade Liqueur', 'Other / Unknown', 'Soft Drink')
);

UPDATE cocktail
SET cocktail_family_id = (SELECT id FROM cocktail_family WHERE name = 'Coffee / Tea')
WHERE cocktail_family_id = (SELECT id FROM cocktail_family WHERE name = 'Shake');

UPDATE cocktail
SET cocktail_family_id = (SELECT id FROM cocktail_family WHERE name = 'Punch / Party Drink')
WHERE cocktail_family_id = (SELECT id FROM cocktail_family WHERE name = 'Beer');

-- 2. Delete the now empty families
DELETE FROM cocktail_family
WHERE name IN ('Homemade Liqueur', 'Other / Unknown', 'Soft Drink', 'Shake', 'Beer');

-- 3. User-friendly names and descriptions with examples
UPDATE cocktail_family SET name = 'Cocktails',
    description = 'The great classics you''d order at a high-end cocktail bar ' ||
                  '- Dry Martini, Gin and Tonic, Old Fashioned'
WHERE name = 'Cocktail';

UPDATE cocktail_family SET name = 'Mixed Drinks',
    description = 'Drinks mixed from several ingredients, perfect for casual parties and refreshments ' ||
                  '- Cuba Libre, Daiquiri, Pina Colada'
WHERE name = 'Ordinary Drink';

UPDATE cocktail_family SET name = 'Shots',
    description = 'Small, quick and strong mouthfuls ' ||
                  '- Fahrenheit 5000, Orange Crush, Tequila Surprise'
WHERE name = 'Shot';

UPDATE cocktail_family SET name = 'Coffee & Dessert Drinks',
    description = 'For the coffee lover and the sweet tooth, perfect for afternoon tea or with dessert ' ||
                  '- Irish Coffee, Jamaican Coffee, Avalanche'
WHERE name = 'Coffee / Tea';

UPDATE cocktail_family SET name = 'Party & Punch',
    description = 'Drinks for holidays and traditions, some with and some without alcohol ' ||
                  '- Mulled Wine, Egg-Nog, Campari Beer'
WHERE name = 'Punch / Party Drink';

UPDATE cocktail_family SET name = 'Alcohol-Free',
    description = 'Made for when you''re not drinking but want more than a plain soda ' ||
                  '- Chocolate Drink, Limeade, Sweet Bananas'
WHERE name = 'Mocktails';

COMMIT;