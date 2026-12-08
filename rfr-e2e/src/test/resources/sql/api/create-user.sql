INSERT INTO `user` (id, username, country_id)
SELECT :id, :username, id
FROM `country`
WHERE code = 'ru'
