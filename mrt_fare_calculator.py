
import datetime
from datetime import date, timedelta

def calculate_mrt_fare(start_date, end_date, wfh_dates):
    """
    計算指定期間內的捷運總金額。

    :param start_date: datetime.date 物件，計算週期的開始日期
    :param end_date: datetime.date 物件，計算週期的結束日期
    :param wfh_dates: 一個包含 datetime.date 物件的列表，表示居家上班的日期
    :return: 總金額
    """
    office_fare = 90  # 進公司的單日金額
    wfh_fare = 60     # 居家上班的單日金額 (別人搭)
    total_fare = 0
    
    current_date = start_date
    while current_date <= end_date:
        # 判斷是否為週末 (星期六是 5, 星期日是 6)
        if current_date.weekday() >= 5:
            print(f"{current_date.strftime('%Y-%m-%d')} 是週末，不計費。")
            current_date += timedelta(days=1)
            continue

        # 判斷是否為居家上班日
        if current_date in wfh_dates:
            total_fare += wfh_fare
            print(f"{current_date.strftime('%Y-%m-%d')} 是居家上班日，費用為 {wfh_fare} 元。")
        else:
            # 是正常上班日
            total_fare += office_fare
            print(f"{current_date.strftime('%Y-%m-%d')} 是公司上班日，費用為 {office_fare} 元。")
            
        current_date += timedelta(days=1)
        
    return total_fare

# --- 請修改以下參數 ---

# 1. 設定計算的開始與結束日期
#    範例：從 2023/10/8 到 2023/11/7
start_date = date(2023, 10, 8)
end_date = date(2023, 11, 7)

# 2. 設定您居家上班的日期
#    請在此列表中加入所有您居家上班的日期
wfh_dates = [
    date(2023, 10, 11),
    date(2023, 10, 18),
    date(2023, 10, 25),
]

# --- 計算開始 ---

total = calculate_mrt_fare(start_date, end_date, wfh_dates)

print("\n" + "="*30)
print(f"計算期間：{start_date.strftime('%Y/%m/%d')} 至 {end_date.strftime('%Y/%m/%d')}")
print(f"總金額為: {total} 元")

if total > 1200:
    print("總金額已超過 1200 元。")
else:
    print(f"總金額未超過 1200 元，還差 {1200 - total} 元。")
print("="*30)

