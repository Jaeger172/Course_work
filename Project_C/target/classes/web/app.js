const API_BASE = '/api';

function showSection(sectionName) {
    document.querySelectorAll('.content-section').forEach(section => {
        section.classList.remove('active');
    });
    document.querySelectorAll('.tab-button').forEach(button => {
        button.classList.remove('active');
    });
    
    document.getElementById(sectionName).classList.add('active');
    event.target.classList.add('active');
    
    loadSectionData(sectionName);
}

function loadSectionData(sectionName) {
    switch(sectionName) {
        case 'products':
            loadProducts();
            break;
        case 'suppliers':
            loadSuppliers();
            break;
        case 'clients':
            loadClients();
            break;
        case 'operations':
            loadOperations();
            break;
        case 'users':
            loadUsers();
            break;
    }
    // Обновляем видимость кнопок при переключении разделов
    setupRoleBasedUI();
}

let currentUser = null;

async function checkAuth() {
    try {
        console.log('Проверка авторизации...');
        const response = await fetch('/auth/check', {
            method: 'GET',
            credentials: 'include'
        });
        console.log('Ответ проверки авторизации, статус:', response.status);
        
        if (response.ok) {
            currentUser = await response.json();
            console.log('Пользователь авторизован:', currentUser);
            document.getElementById('user-info').textContent = `Пользователь: ${currentUser.username} (${getRoleName(currentUser.role)})`;
            
            // Показываем вкладку пользователей только для суперадмина
            if (currentUser.role === 'SUPERADMIN' || currentUser.username === 'superadmin') {
                document.getElementById('users-tab').style.display = 'block';
            }
            
            // Скрываем кнопки в зависимости от роли
            setupRoleBasedUI();
            
            return true;
        } else {
            console.log('Не авторизован, редирект на login.html');
            window.location.href = '/login.html';
            return false;
        }
    } catch (error) {
        console.error('Ошибка проверки авторизации:', error);
        window.location.href = '/login.html';
        return false;
    }
}

function setupRoleBasedUI() {
    if (!currentUser) return;
    
    const role = currentUser.role;
    const isSuperAdmin = role === 'SUPERADMIN' || currentUser.username === 'superadmin';
    const isManager = role === 'MANAGER';
    const isWarehouseKeeper = role === 'WAREHOUSE_KEEPER';
    
    // Товары: только суперадмин и кладовщик могут управлять
    const productsAddBtn = document.querySelector('#products .section-header .btn-primary');
    if (productsAddBtn) {
        productsAddBtn.style.display = (isSuperAdmin || isWarehouseKeeper) ? 'inline-flex' : 'none';
    }
    
    // Поставщики: только суперадмин и менеджер могут управлять
    const suppliersAddBtn = document.querySelector('#suppliers .section-header .btn-primary');
    if (suppliersAddBtn) {
        suppliersAddBtn.style.display = (isSuperAdmin || isManager) ? 'inline-flex' : 'none';
    }
    
    // Клиенты: только суперадмин и менеджер могут управлять
    const clientsAddBtn = document.querySelector('#clients .section-header .btn-primary');
    if (clientsAddBtn) {
        clientsAddBtn.style.display = (isSuperAdmin || isManager) ? 'inline-flex' : 'none';
    }
    
    // Операции: только суперадмин и кладовщик могут создавать
    const operationsAddBtn = document.querySelector('#operations .section-header .btn-primary');
    if (operationsAddBtn) {
        operationsAddBtn.style.display = (isSuperAdmin || isWarehouseKeeper) ? 'inline-flex' : 'none';
    }
    
    // Пользователи: только суперадмин может управлять
    const usersAddBtn = document.querySelector('#users .section-header .btn-primary');
    if (usersAddBtn) {
        usersAddBtn.style.display = isSuperAdmin ? 'inline-flex' : 'none';
    }
}

function getRoleName(role) {
    const roles = {
        'SUPERADMIN': 'Супер-администратор',
        'MANAGER': 'Менеджер',
        'WAREHOUSE_KEEPER': 'Кладовщик'
    };
    return roles[role] || role;
}

async function logout() {
    try {
        await fetch('/auth/logout', { method: 'POST' });
        window.location.href = '/login.html';
    } catch (error) {
        window.location.href = '/login.html';
    }
}

async function loadUsers() {
    try {
        const response = await fetch(`${API_BASE}/users`);
        if (!response.ok) {
            throw new Error('Ошибка загрузки пользователей');
        }
        const users = await response.json();
        const tbody = document.getElementById('users-tbody');
        const isSuperAdmin = currentUser && (currentUser.role === 'SUPERADMIN' || currentUser.username === 'superadmin');
        
        tbody.innerHTML = users.map(user => {
            const isSuperAdminUser = user.username === 'superadmin' || user.role === 'SUPERADMIN';
            const canEdit = isSuperAdmin && !isSuperAdminUser;
            const canDelete = isSuperAdmin && !isSuperAdminUser;
            
            return `
            <tr>
                <td>${user.id}</td>
                <td>${user.username}</td>
                <td>${isSuperAdminUser ? '' : (user.password || '***')}</td>
                <td>${getRoleName(user.role)}</td>
                <td>${isSuperAdminUser ? '' : (user.fullName || '')}</td>
                <td>${user.email || ''}</td>
                <td>${user.phone || ''}</td>
                <td style="white-space: nowrap;">
                    ${canEdit ? `<button class="btn btn-edit" onclick="editUser(${user.id})">Изменить</button>` : ''}
                    ${canDelete ? `<button class="btn btn-danger" onclick="deleteUser(${user.id})">Удалить</button>` : ''}
                    ${!canEdit && !canDelete ? '<span style="color: #999;">Недоступно</span>' : ''}
                </td>
            </tr>
            `;
        }).join('');
    } catch (error) {
        console.error('Ошибка загрузки пользователей:', error);
        document.getElementById('users-tbody').innerHTML = 
            '<tr><td colspan="8">Ошибка загрузки данных</td></tr>';
    }
}

function openUserModal(user = null) {
    const isSuperAdminUser = user && (user.username === 'superadmin' || user.role === 'SUPERADMIN');
    
    const modalBody = document.getElementById('modal-body');
    modalBody.innerHTML = `
        <h2>${user ? 'Редактировать пользователя' : 'Добавить пользователя'}</h2>
        <form id="user-form">
            <input type="hidden" id="user-id" value="${user?.id || ''}">
            <div class="form-group">
                <label>Логин *</label>
                <input type="text" id="user-username" value="${user?.username || ''}" required ${isSuperAdminUser ? 'readonly' : ''}>
                ${isSuperAdminUser ? '<small style="color: #999;">Логин суперадмина нельзя изменить</small>' : ''}
            </div>
            <div class="form-group">
                <label>Пароль *</label>
                <input type="text" id="user-password" value="${user && !isSuperAdminUser ? '' : ''}" required ${isSuperAdminUser ? 'readonly' : ''}>
                ${isSuperAdminUser ? '<small style="color: #999;">Пароль суперадмина нельзя изменить</small>' : '<small style="color: #666;">Минимум 6 символов, буквы и цифры/спецсимволы</small>'}
            </div>
            <div class="form-group">
                <label>Роль *</label>
                <select id="user-role" required ${isSuperAdminUser ? 'disabled' : ''}>
                    <option value="SUPERADMIN" ${user?.role === 'SUPERADMIN' ? 'selected' : ''}>Супер-администратор</option>
                    <option value="MANAGER" ${user?.role === 'MANAGER' ? 'selected' : ''}>Менеджер</option>
                    <option value="WAREHOUSE_KEEPER" ${user?.role === 'WAREHOUSE_KEEPER' ? 'selected' : ''}>Кладовщик</option>
                </select>
                ${isSuperAdminUser ? '<small style="color: #999;">Роль суперадмина нельзя изменить</small>' : ''}
            </div>
            ${!isSuperAdminUser ? `
            <div class="form-group">
                <label>ФИО</label>
                <input type="text" id="user-fullname" value="${user?.fullName || ''}">
            </div>
            ` : ''}
            <div class="form-group">
                <label>Email</label>
                <input type="email" id="user-email" value="${user?.email || ''}">
            </div>
            <div class="form-group">
                <label>Телефон</label>
                <input type="text" id="user-phone" value="${user?.phone || ''}">
            </div>
            <div class="form-actions">
                <button type="button" class="btn btn-cancel" onclick="closeModal()">Отмена</button>
                ${!isSuperAdminUser ? '<button type="submit" class="btn btn-submit">Сохранить</button>' : ''}
            </div>
        </form>
    `;
    document.getElementById('modal-overlay').classList.add('active');
    
    if (!isSuperAdminUser) {
        document.getElementById('user-form').onsubmit = async (e) => {
            e.preventDefault();
            const fullNameInput = document.getElementById('user-fullname');
            const userData = {
                id: document.getElementById('user-id').value ? parseInt(document.getElementById('user-id').value) : null,
                username: document.getElementById('user-username').value,
                password: document.getElementById('user-password').value,
                role: document.getElementById('user-role').value,
                fullName: fullNameInput ? fullNameInput.value : '',
                email: document.getElementById('user-email').value,
                phone: document.getElementById('user-phone').value
            };
            
            try {
                const method = userData.id ? 'PUT' : 'POST';
                const response = await fetch(`${API_BASE}/users`, {
                    method: method,
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(userData)
                });
                
                if (!response.ok) {
                    const error = await response.json();
                    throw new Error(error.error || 'Ошибка сохранения');
                }
                
                closeModal();
                await new Promise(resolve => setTimeout(resolve, 100));
                loadUsers();
            } catch (error) {
                alert('Ошибка сохранения пользователя: ' + error.message);
            }
        };
    }
}

async function editUser(id) {
    const response = await fetch(`${API_BASE}/users/${id}`);
    if (response.ok) {
        const user = await response.json();
        openUserModal(user);
    } else {
        alert('Ошибка загрузки пользователя');
    }
}

async function deleteUser(id) {
    if (!confirm('Вы уверены, что хотите удалить этого пользователя?')) return;
    try {
        const response = await fetch(`${API_BASE}/users/${id}`, { method: 'DELETE' });
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.error || 'Ошибка удаления');
        }
        await new Promise(resolve => setTimeout(resolve, 100));
        loadUsers();
    } catch (error) {
        alert('Ошибка удаления пользователя: ' + error.message);
    }
}

async function loadProducts() {
    try {
        const response = await fetch(`${API_BASE}/products`);
        const products = await response.json();
        const tbody = document.getElementById('products-tbody');
        const canManage = currentUser && (currentUser.role === 'SUPERADMIN' || currentUser.username === 'superadmin' || currentUser.role === 'WAREHOUSE_KEEPER');
        
        tbody.innerHTML = products.map(product => `
            <tr>
                <td>${product.id}</td>
                <td>${product.name}</td>
                <td>${product.description || ''}</td>
                <td>${product.price} ₽</td>
                <td>${product.quantity}</td>
                <td>${product.unit}</td>
                <td>
                    ${canManage ? `<button class="btn btn-edit" onclick="editProduct(${product.id})">Изменить</button>
                    <button class="btn btn-danger" onclick="deleteProduct(${product.id})">Удалить</button>` : '<span style="color: #999;">Нет доступа</span>'}
                </td>
            </tr>
        `).join('');
    } catch (error) {
        console.error('Ошибка загрузки товаров:', error);
        document.getElementById('products-tbody').innerHTML = 
            '<tr><td colspan="7">Ошибка загрузки данных</td></tr>';
    }
}

function openProductModal(product = null) {
    const modalBody = document.getElementById('modal-body');
    modalBody.innerHTML = `
        <h2>${product ? 'Редактировать товар' : 'Добавить товар'}</h2>
        <form id="product-form">
            <input type="hidden" id="product-id" value="${product?.id || ''}">
            <div class="form-group">
                <label>Название *</label>
                <input type="text" id="product-name" value="${product?.name || ''}" required>
            </div>
            <div class="form-group">
                <label>Описание</label>
                <textarea id="product-description">${product?.description || ''}</textarea>
            </div>
            <div class="form-group">
                <label>Цена *</label>
                <input type="number" id="product-price" step="0.01" value="${product?.price || ''}" required>
            </div>
            <div class="form-group">
                <label>Количество *</label>
                <input type="number" id="product-quantity" value="${product?.quantity || ''}" required>
            </div>
            <div class="form-group">
                <label>Единица измерения *</label>
                <input type="text" id="product-unit" value="${product?.unit || 'шт'}" required>
            </div>
            <div class="form-actions">
                <button type="button" class="btn btn-cancel" onclick="closeModal()">Отмена</button>
                <button type="submit" class="btn btn-submit">Сохранить</button>
            </div>
        </form>
    `;
    document.getElementById('modal-overlay').classList.add('active');
    
    document.getElementById('product-form').onsubmit = async (e) => {
        e.preventDefault();
        const productData = {
            id: document.getElementById('product-id').value ? parseInt(document.getElementById('product-id').value) : null,
            name: document.getElementById('product-name').value,
            description: document.getElementById('product-description').value,
            price: parseFloat(document.getElementById('product-price').value),
            quantity: parseInt(document.getElementById('product-quantity').value),
            unit: document.getElementById('product-unit').value
        };
        
        try {
            const url = productData.id ? `${API_BASE}/products` : `${API_BASE}/products`;
            const method = productData.id ? 'PUT' : 'POST';
            await fetch(url, {
                method: method,
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(productData)
            });
            closeModal();
            loadProducts();
        } catch (error) {
            alert('Ошибка сохранения товара: ' + error.message);
        }
    };
}

async function editProduct(id) {
    const response = await fetch(`${API_BASE}/products/${id}`);
    const product = await response.json();
    openProductModal(product);
}

async function deleteProduct(id) {
    if (!confirm('Вы уверены, что хотите удалить этот товар?')) return;
    try {
        const response = await fetch(`${API_BASE}/products/${id}`, { method: 'DELETE' });
        if (!response.ok) {
            const error = await response.json().catch(() => ({ error: 'Ошибка удаления' }));
            throw new Error(error.error || 'Ошибка удаления');
        }
        // Небольшая задержка для завершения пересчета ID на сервере
        await new Promise(resolve => setTimeout(resolve, 100));
        loadProducts();
    } catch (error) {
        alert('Ошибка удаления товара: ' + error.message);
    }
}

async function loadSuppliers() {
    try {
        const response = await fetch(`${API_BASE}/suppliers`);
        const suppliers = await response.json();
        const tbody = document.getElementById('suppliers-tbody');
        const canManage = currentUser && (currentUser.role === 'SUPERADMIN' || currentUser.username === 'superadmin' || currentUser.role === 'MANAGER');
        
        tbody.innerHTML = suppliers.map(supplier => `
            <tr>
                <td>${supplier.id}</td>
                <td>${supplier.name}</td>
                <td>${supplier.contactPerson || ''}</td>
                <td>${supplier.phone || ''}</td>
                <td>${supplier.email || ''}</td>
                <td>${supplier.address || ''}</td>
                <td>
                    ${canManage ? `<button class="btn btn-edit" onclick="editSupplier(${supplier.id})">Изменить</button>
                    <button class="btn btn-danger" onclick="deleteSupplier(${supplier.id})">Удалить</button>` : '<span style="color: #999;">Нет доступа</span>'}
                </td>
            </tr>
        `).join('');
    } catch (error) {
        console.error('Ошибка загрузки поставщиков:', error);
        document.getElementById('suppliers-tbody').innerHTML = 
            '<tr><td colspan="7">Ошибка загрузки данных</td></tr>';
    }
}

function openSupplierModal(supplier = null) {
    const modalBody = document.getElementById('modal-body');
    modalBody.innerHTML = `
        <h2>${supplier ? 'Редактировать поставщика' : 'Добавить поставщика'}</h2>
        <form id="supplier-form">
            <input type="hidden" id="supplier-id" value="${supplier?.id || ''}">
            <div class="form-group">
                <label>Название *</label>
                <input type="text" id="supplier-name" value="${supplier?.name || ''}" required>
            </div>
            <div class="form-group">
                <label>Контактное лицо</label>
                <input type="text" id="supplier-contact" value="${supplier?.contactPerson || ''}">
            </div>
            <div class="form-group">
                <label>Телефон</label>
                <input type="text" id="supplier-phone" value="${supplier?.phone || ''}">
            </div>
            <div class="form-group">
                <label>Email</label>
                <input type="email" id="supplier-email" value="${supplier?.email || ''}">
            </div>
            <div class="form-group">
                <label>Адрес</label>
                <textarea id="supplier-address">${supplier?.address || ''}</textarea>
            </div>
            <div class="form-actions">
                <button type="button" class="btn btn-cancel" onclick="closeModal()">Отмена</button>
                <button type="submit" class="btn btn-submit">Сохранить</button>
            </div>
        </form>
    `;
    document.getElementById('modal-overlay').classList.add('active');
    
    document.getElementById('supplier-form').onsubmit = async (e) => {
        e.preventDefault();
        const supplierData = {
            id: document.getElementById('supplier-id').value ? parseInt(document.getElementById('supplier-id').value) : null,
            name: document.getElementById('supplier-name').value,
            contactPerson: document.getElementById('supplier-contact').value,
            phone: document.getElementById('supplier-phone').value,
            email: document.getElementById('supplier-email').value,
            address: document.getElementById('supplier-address').value
        };
        
        try {
            const method = supplierData.id ? 'PUT' : 'POST';
            await fetch(`${API_BASE}/suppliers`, {
                method: method,
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(supplierData)
            });
            closeModal();
            loadSuppliers();
        } catch (error) {
            alert('Ошибка сохранения поставщика: ' + error.message);
        }
    };
}

async function editSupplier(id) {
    const response = await fetch(`${API_BASE}/suppliers/${id}`);
    const supplier = await response.json();
    openSupplierModal(supplier);
}

async function deleteSupplier(id) {
    if (!confirm('Вы уверены, что хотите удалить этого поставщика?')) return;
    try {
        const response = await fetch(`${API_BASE}/suppliers/${id}`, { method: 'DELETE' });
        if (!response.ok) {
            const error = await response.json().catch(() => ({ error: 'Ошибка удаления' }));
            throw new Error(error.error || 'Ошибка удаления');
        }
        await new Promise(resolve => setTimeout(resolve, 100));
        loadSuppliers();
    } catch (error) {
        alert('Ошибка удаления поставщика: ' + error.message);
    }
}

async function loadClients() {
    try {
        const response = await fetch(`${API_BASE}/clients`);
        const clients = await response.json();
        const tbody = document.getElementById('clients-tbody');
        const canManage = currentUser && (currentUser.role === 'SUPERADMIN' || currentUser.username === 'superadmin' || currentUser.role === 'MANAGER');
        
        tbody.innerHTML = clients.map(client => `
            <tr>
                <td>${client.id}</td>
                <td>${client.name}</td>
                <td>${client.contactPerson || ''}</td>
                <td>${client.phone || ''}</td>
                <td>${client.email || ''}</td>
                <td>${client.address || ''}</td>
                <td>
                    ${canManage ? `<button class="btn btn-edit" onclick="editClient(${client.id})">Изменить</button>
                    <button class="btn btn-danger" onclick="deleteClient(${client.id})">Удалить</button>` : '<span style="color: #999;">Нет доступа</span>'}
                </td>
            </tr>
        `).join('');
    } catch (error) {
        console.error('Ошибка загрузки клиентов:', error);
        document.getElementById('clients-tbody').innerHTML = 
            '<tr><td colspan="7">Ошибка загрузки данных</td></tr>';
    }
}

function openClientModal(client = null) {
    const modalBody = document.getElementById('modal-body');
    modalBody.innerHTML = `
        <h2>${client ? 'Редактировать клиента' : 'Добавить клиента'}</h2>
        <form id="client-form">
            <input type="hidden" id="client-id" value="${client?.id || ''}">
            <div class="form-group">
                <label>Название *</label>
                <input type="text" id="client-name" value="${client?.name || ''}" required>
            </div>
            <div class="form-group">
                <label>Контактное лицо</label>
                <input type="text" id="client-contact" value="${client?.contactPerson || ''}">
            </div>
            <div class="form-group">
                <label>Телефон</label>
                <input type="text" id="client-phone" value="${client?.phone || ''}">
            </div>
            <div class="form-group">
                <label>Email</label>
                <input type="email" id="client-email" value="${client?.email || ''}">
            </div>
            <div class="form-group">
                <label>Адрес</label>
                <textarea id="client-address">${client?.address || ''}</textarea>
            </div>
            <div class="form-actions">
                <button type="button" class="btn btn-cancel" onclick="closeModal()">Отмена</button>
                <button type="submit" class="btn btn-submit">Сохранить</button>
            </div>
        </form>
    `;
    document.getElementById('modal-overlay').classList.add('active');
    
    document.getElementById('client-form').onsubmit = async (e) => {
        e.preventDefault();
        const clientData = {
            id: document.getElementById('client-id').value ? parseInt(document.getElementById('client-id').value) : null,
            name: document.getElementById('client-name').value,
            contactPerson: document.getElementById('client-contact').value,
            phone: document.getElementById('client-phone').value,
            email: document.getElementById('client-email').value,
            address: document.getElementById('client-address').value
        };
        
        try {
            const method = clientData.id ? 'PUT' : 'POST';
            await fetch(`${API_BASE}/clients`, {
                method: method,
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(clientData)
            });
            closeModal();
            loadClients();
        } catch (error) {
            alert('Ошибка сохранения клиента: ' + error.message);
        }
    };
}

async function editClient(id) {
    const response = await fetch(`${API_BASE}/clients/${id}`);
    const client = await response.json();
    openClientModal(client);
}

async function deleteClient(id) {
    if (!confirm('Вы уверены, что хотите удалить этого клиента?')) return;
    try {
        const response = await fetch(`${API_BASE}/clients/${id}`, { method: 'DELETE' });
        if (!response.ok) {
            const error = await response.json().catch(() => ({ error: 'Ошибка удаления' }));
            throw new Error(error.error || 'Ошибка удаления');
        }
        await new Promise(resolve => setTimeout(resolve, 100));
        loadClients();
    } catch (error) {
        alert('Ошибка удаления клиента: ' + error.message);
    }
}

async function loadOperations() {
    try {
        const response = await fetch(`${API_BASE}/operations`);
        const operations = await response.json();
        const tbody = document.getElementById('operations-tbody');
        const canEdit = currentUser && (currentUser.role === 'SUPERADMIN' || currentUser.username === 'superadmin' || currentUser.role === 'WAREHOUSE_KEEPER');
        const canDelete = currentUser && (currentUser.role === 'SUPERADMIN' || currentUser.username === 'superadmin' || currentUser.role === 'WAREHOUSE_KEEPER');
        
        tbody.innerHTML = operations.map(operation => `
            <tr>
                <td>${operation.id}</td>
                <td><span class="badge ${operation.operationType === 'INCOME' ? 'badge-success' : 'badge-danger'}">
                    ${operation.operationType === 'INCOME' ? 'Приход' : 'Расход'}
                </span></td>
                <td>${operation.productName || ''}</td>
                <td>${operation.quantity}</td>
                <td>${new Date(operation.operationDate).toLocaleString('ru-RU')}</td>
                <td>${operation.operationType === 'INCOME' ? (operation.supplierName || '') : (operation.clientName || '')}</td>
                <td>
                    ${canEdit ? `<button class="btn btn-edit" onclick="editOperation(${operation.id})">Изменить</button>` : ''}
                    ${canDelete ? `<button class="btn btn-danger" onclick="deleteOperation(${operation.id})">Удалить</button>` : ''}
                    ${!canEdit && !canDelete ? '<span style="color: #999;">Нет доступа</span>' : ''}
                </td>
            </tr>
        `).join('');
    } catch (error) {
        console.error('Ошибка загрузки операций:', error);
        document.getElementById('operations-tbody').innerHTML = 
            '<tr><td colspan="7">Ошибка загрузки данных</td></tr>';
    }
}

async function openOperationModal(operation = null) {
    const [products, suppliers, clients] = await Promise.all([
        fetch(`${API_BASE}/products`).then(r => r.json()),
        fetch(`${API_BASE}/suppliers`).then(r => r.json()),
        fetch(`${API_BASE}/clients`).then(r => r.json())
    ]);
    
    const modalBody = document.getElementById('modal-body');
    const isEdit = operation !== null;
    const operationType = operation?.operationType || 'INCOME';
    
    modalBody.innerHTML = `
        <h2>${isEdit ? 'Редактировать операцию' : 'Добавить операцию'}</h2>
        <form id="operation-form">
            <input type="hidden" id="operation-id" value="${operation?.id || ''}">
            <div class="form-group">
                <label>Тип операции *</label>
                <select id="operation-type" required onchange="toggleOperationPartner()">
                    <option value="INCOME" ${operationType === 'INCOME' ? 'selected' : ''}>Приход</option>
                    <option value="OUTCOME" ${operationType === 'OUTCOME' ? 'selected' : ''}>Расход</option>
                </select>
            </div>
            <div class="form-group">
                <label>Товар *</label>
                <select id="operation-product-select" onchange="toggleProductInput()">
                    <option value="">-- Выберите товар${operationType === 'INCOME' ? ' или укажите новый' : ''} --</option>
                    ${products.map(p => `<option value="${p.id}" ${operation?.productId === p.id ? 'selected' : ''}>${p.name}</option>`).join('')}
                    ${operationType === 'INCOME' ? '<option value="new">+ Добавить новый товар</option>' : ''}
                </select>
            </div>
            <div class="form-group" id="new-product-group" style="display: none;">
                <label>Наименование нового товара *</label>
                <input type="text" id="operation-product-name" placeholder="Введите наименование товара">
                <small style="color: #666;">Товар будет создан автоматически с нулевой ценой. Цену можно указать позже в разделе "Товары"</small>
            </div>
            <div class="form-group">
                <label>Количество *</label>
                <input type="number" id="operation-quantity" min="1" value="${operation?.quantity || ''}" required>
            </div>
            <div class="form-group" id="supplier-group" style="display: ${operationType === 'INCOME' ? 'block' : 'none'};">
                <label>Поставщик *</label>
                <select id="operation-supplier">
                    ${suppliers.map(s => `<option value="${s.id}" ${operation?.supplierId === s.id ? 'selected' : ''}>${s.name}</option>`).join('')}
                </select>
            </div>
            <div class="form-group" id="client-group" style="display: ${operationType === 'OUTCOME' ? 'block' : 'none'};">
                <label>Клиент *</label>
                <select id="operation-client">
                    ${clients.map(c => `<option value="${c.id}" ${operation?.clientId === c.id ? 'selected' : ''}>${c.name}</option>`).join('')}
                </select>
            </div>
            <div class="form-actions">
                <button type="button" class="btn btn-cancel" onclick="closeModal()">Отмена</button>
                <button type="submit" class="btn btn-submit">Сохранить</button>
            </div>
        </form>
    `;
    document.getElementById('modal-overlay').classList.add('active');
    
    // Инициализация при редактировании
    if (isEdit && operation?.productId) {
        const select = document.getElementById('operation-product-select');
        select.value = operation.productId;
        // Скрываем поле нового товара при редактировании
        document.getElementById('new-product-group').style.display = 'none';
    }
    
    document.getElementById('operation-form').onsubmit = async (e) => {
        e.preventDefault();
        const opType = document.getElementById('operation-type').value;
        const productSelect = document.getElementById('operation-product-select').value;
        const newProductName = document.getElementById('operation-product-name').value.trim();
        
        // Проверяем, выбран ли существующий товар или указано новое наименование
        let productId = null;
        let productName = null;
        
        if (productSelect && productSelect !== 'new' && productSelect !== '') {
            productId = parseInt(productSelect);
        } else if (newProductName) {
            productName = newProductName;
        } else {
            alert('Необходимо выбрать товар или указать наименование нового товара');
            return;
        }
        
        const operationData = {
            id: document.getElementById('operation-id').value ? parseInt(document.getElementById('operation-id').value) : null,
            operationType: opType,
            productId: productId,
            productName: productName,
            quantity: parseInt(document.getElementById('operation-quantity').value),
            supplierId: opType === 'INCOME' ? parseInt(document.getElementById('operation-supplier').value) : null,
            clientId: opType === 'OUTCOME' ? parseInt(document.getElementById('operation-client').value) : null,
            operationDate: operation?.operationDate || new Date().toISOString()
        };
        
        try {
            const method = operationData.id ? 'PUT' : 'POST';
            const response = await fetch(`${API_BASE}/operations`, {
                method: method,
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(operationData)
            });
            
            if (!response.ok) {
                const errorData = await response.json().catch(() => ({ error: 'Неизвестная ошибка сервера' }));
                throw new Error(errorData.error || `Ошибка ${response.status}: ${response.statusText}`);
            }
            
            closeModal();
            loadOperations();
            loadProducts(); // Обновляем количество товаров
        } catch (error) {
            alert('Ошибка сохранения операции: ' + error.message);
            console.error('Ошибка при сохранении операции:', error);
        }
    };
}

async function editOperation(id) {
    const response = await fetch(`${API_BASE}/operations/${id}`);
    const operation = await response.json();
    openOperationModal(operation);
}

function toggleOperationPartner() {
    const type = document.getElementById('operation-type').value;
    const supplierGroup = document.getElementById('supplier-group');
    const clientGroup = document.getElementById('client-group');
    const productSelect = document.getElementById('operation-product-select');
    const newProductGroup = document.getElementById('new-product-group');
    const newProductInput = document.getElementById('operation-product-name');
    
    supplierGroup.style.display = type === 'INCOME' ? 'block' : 'none';
    clientGroup.style.display = type === 'OUTCOME' ? 'block' : 'none';
    
    // При смене типа операции на "Расход" убираем опцию "Добавить новый товар"
    if (type === 'OUTCOME') {
        // Удаляем опцию "Добавить новый товар", если она есть
        const newOption = productSelect.querySelector('option[value="new"]');
        if (newOption) {
            newOption.remove();
        }
        // Скрываем поле нового товара
        newProductGroup.style.display = 'none';
        newProductInput.required = false;
        newProductInput.value = '';
        // Если было выбрано "новый товар", сбрасываем выбор
        if (productSelect.value === 'new') {
            productSelect.value = '';
        }
    } else if (type === 'INCOME') {
        // При типе "Приход" добавляем опцию "Добавить новый товар", если её нет
        const newOption = productSelect.querySelector('option[value="new"]');
        if (!newOption) {
            const option = document.createElement('option');
            option.value = 'new';
            option.textContent = '+ Добавить новый товар';
            productSelect.appendChild(option);
        }
    }
}

function toggleProductInput() {
    const select = document.getElementById('operation-product-select');
    const newProductGroup = document.getElementById('new-product-group');
    const newProductInput = document.getElementById('operation-product-name');
    
    if (select.value === 'new') {
        newProductGroup.style.display = 'block';
        newProductInput.required = true;
        newProductInput.focus();
    } else {
        newProductGroup.style.display = 'none';
        newProductInput.required = false;
        newProductInput.value = '';
    }
}

async function deleteOperation(id) {
    if (!confirm('Вы уверены, что хотите удалить эту операцию?')) return;
    try {
        const response = await fetch(`${API_BASE}/operations/${id}`, { method: 'DELETE' });
        if (!response.ok) {
            const error = await response.json().catch(() => ({ error: 'Ошибка удаления' }));
            throw new Error(error.error || 'Ошибка удаления');
        }
        await new Promise(resolve => setTimeout(resolve, 100));
        loadOperations();
        loadProducts(); // Обновляем количество товаров
    } catch (error) {
        alert('Ошибка удаления операции: ' + error.message);
    }
}

function closeModal() {
    document.getElementById('modal-overlay').classList.remove('active');
}

document.addEventListener('DOMContentLoaded', () => {
    checkAuth().then(() => {
        loadProducts();
    });
});

