document.addEventListener('DOMContentLoaded', function () {
    const startDateInput = document.getElementById('startDate');
    const endDateInput = document.getElementById('endDate');
    const generateDaysButton = document.getElementById('generateDays');
    const daysListDiv = document.getElementById('days-list');
    const calculateButton = document.getElementById('calculate');
    const resultDiv = document.getElementById('result');

    generateDaysButton.addEventListener('click', function () {
        const startDate = startDateInput.value;
        const endDate = endDateInput.value;

        if (!startDate || !endDate) {
            alert('請先選擇開始與結束日期。');
            return;
        }

        daysListDiv.innerHTML = '<p>正在載入日期...</p>'; // Show loading indicator

        fetch(`/workdays?startDate=${startDate}&endDate=${endDate}`)
            .then(response => {
                if (!response.ok) {
                    throw new Error('Network response was not ok');
                }
                return response.json();
            })
            .then(workdays => {
                daysListDiv.innerHTML = ''; // Clear loading indicator

                if (workdays.length === 0) {
                    daysListDiv.innerHTML = '<p>此期間內沒有工作日。</p>';
                    return;
                }

                workdays.forEach(workday => {
                    const dayContainer = document.createElement('div');
                    dayContainer.className = 'day-container';

                    const label = document.createElement('label');
                    label.className = 'day-label';
                    label.textContent = workday;

                    // Create a dropdown (select) element instead of a checkbox
                    const select = document.createElement('select');
                    select.className = 'day-status-select';
                    select.dataset.date = workday; // Store the date on the element

                    // Option 1: Office (Default)
                    const optionOffice = document.createElement('option');
                    optionOffice.value = 'OFFICE';
                    optionOffice.textContent = '進公司';
                    select.appendChild(optionOffice);

                    // Option 2: Work From Home
                    const optionWfh = document.createElement('option');
                    optionWfh.value = 'WFH';
                    optionWfh.textContent = '居家上班';
                    select.appendChild(optionWfh);

                    // Option 3: Leave
                    const optionLeave = document.createElement('option');
                    optionLeave.value = 'LEAVE';
                    optionLeave.textContent = '休假';
                    select.appendChild(optionLeave);

                    dayContainer.appendChild(label);
                    dayContainer.appendChild(select);
                    daysListDiv.appendChild(dayContainer);
                });
            })
            .catch(error => {
                console.error('Error fetching workdays:', error);
                daysListDiv.innerHTML = '<p style="color: red;">無法載入工作日資料，請檢查主控台錯誤或稍後再試。</p>';
            });
    });

    calculateButton.addEventListener('click', function() {
        const dayStatuses = [];
        const selects = daysListDiv.querySelectorAll('.day-status-select');
        
        selects.forEach(select => {
            dayStatuses.push({
                date: select.dataset.date,
                status: select.value
            });
        });

        const data = {
            dayStatuses: dayStatuses
        };

        fetch('/calculate', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(data),
        })
        .then(response => response.json())
        .then(data => {
            let resultHTML = `<h3>計算結果</h3>
                              <p>總金額: ${data.totalFare} 元</p>`;
            if (data.totalFare > 1200) {
                resultHTML += `<p style="color: red;">總金額已超過 1200 元。</p>`;
            } else {
                resultHTML += `<p style="color: green;">總金額未超過 1200 元，還差 ${1200 - data.totalFare} 元。</p>`;
            }
            resultDiv.innerHTML = resultHTML;
        })
        .catch((error) => {
            console.error('Error:', error);
            resultDiv.innerHTML = `<p style="color: red;">計算失敗，請檢查主控台錯誤。</p>`;
        });
    });
});
