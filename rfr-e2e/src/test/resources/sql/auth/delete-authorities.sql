DELETE a
FROM `authority` a
  JOIN `user` u ON u.id = a.user_id
WHERE u.username = :username
