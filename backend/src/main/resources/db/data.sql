
INSERT OR IGNORE INTO itineraries (id, customer_name, contact_phone, travel_person_count, travel_date, important_notes, code) VALUES 
(1, '张三', '13800138000', 2, '2024-06-20', '提前一天到达集合地点', '1234567890'),
(2, '李四', '13900139000', 3, '2024-07-05', '带好学生证享受优惠', '1234567891');


INSERT OR IGNORE INTO itinerary_details (id, itinerary_id, travel_date, itinerary_info, accommodation_area, vouchers, remarks) VALUES
(1, 1, '2024-06-20', '上午抵达，下午外滩、南京路步行街', '黄浦区', '', '注意防晒'),
(2, 1, '2024-06-21', '迪士尼一日游', '浦东新区', '', '提前在线购票'),
(3, 2, '2024-07-05', '宽窄巷子、美食打卡', '青羊区', '', '尝试当地特色小吃'),
(4, 2, '2024-07-06', '都江堰景区游览', '都江堰市', '', '准备雨具');

