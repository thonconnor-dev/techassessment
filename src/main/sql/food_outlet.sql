SELECT 'subscribed' as visitor_type, count(id) as total_visitors, AVG(EXTRACT(EPOCH FROM (end_dt::timestamp - start_dt::timestamp))) as avg_view_length_seconds
	FROM subscribed_viewers
UNION ALL
SELECT 'anonymous' as visitor_type, count(id) as total_visitors, AVG(EXTRACT(EPOCH FROM (end_dt::timestamp - start_dt::timestamp))) as avg_view_length_seconds
	FROM anonymous_viewers
ORDER BY visitor_type;
