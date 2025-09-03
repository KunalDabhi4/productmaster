var table;
var editMode = false;
var editProductId = null;
var existingNames = [];

$(document).ready(function() {
  $('#exportExcel').on('click', function () {
      var searchVal = $('.dataTables_filter input[type=search]').val();

      console.log("Search value: " + searchVal);

      $.ajax({
          url: '/api/product/export/excel',
          method: 'GET',
          data: { search: searchVal },
          xhrFields: {
              responseType: 'blob'
          },
          success: function (data) {
              var blob = new Blob([data], {
                  type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
              });
              var link = document.createElement('a');
              link.href = URL.createObjectURL(blob);
              link.download = 'products.xlsx';
              document.body.appendChild(link);
              link.click();
              document.body.removeChild(link);
          },
          error: function (xhr) {
              console.error("Excel download error:", xhr);
          }
      });
  });


  loadCategoryDropdown();
  loadSubcategoryDropdown();
  loadProductList();

  $('.add-btn').click(function() {
    resetForm();
    $('.addmodal').modal('show');
    $('#productActive').closest('.form-check').hide();
  });

  $('#productName').on('keypress input', function(e) {
    var regex = /^[a-zA-Z0-9 ]*$/;
    var char  = String.fromCharCode(e.which || e.charCode);
    if (!regex.test(char) || $(this).val().length >= 28 && e.type === 'keypress') {
      e.preventDefault(); return false;
    }
  });

  $('#productDescription').on('keypress input', function(e) {
    var regex = /^[a-zA-Z0-9 ]*$/;
    var char  = String.fromCharCode(e.which || e.charCode);
    if (!regex.test(char) || $(this).val().length >= 100 && e.type === 'keypress') {
      e.preventDefault(); return false;
    }
  });
  
  $('#productImage').on('change', function() {
    var file = this.files[0];
    if (file) {
      var reader = new FileReader();
      reader.onload = function(e) {
        $('#productImage').attr('src', e.target.result).show();
      }
      reader.readAsDataURL(file);
    } else {
      $('#productImage').hide();
    }
  });
	
	$('#toastr-successs').click(function () {
	  var categoryId = $('#categoryDropdown').val();
	  var subcategoryId = $('#subcategoryDropdown').val();
	  var name = $('#productName').val().trim();
	  var desc = $('#productDescription').val().trim();
	  var price = $('#productPrice').val().trim();
	  var serialNo = $('#productSerialNo').val().trim();
	  var manufactureDate = $('#start_date').val().trim();
	  var warrantySupport = $('#productWarrantySupport').val().trim();
	  var condition = $('input[name="optradio"]:checked').val();

	  var fileInput = $('#productImage')[0];
	  var imageFile = fileInput.files.length > 0 ? fileInput.files[0] : null;

	  var colors = $('input[name="option1"]:checked').map(function () {
	    return this.value;
	  }).get();
	  var color = colors.join(", ");

	  var discount = $('#productDiscount').val().trim();
	  var validFrom = $('#validfrom_date').val().trim();
	  var validTo = $('#validto_date').val().trim();

	  if (!categoryId || !subcategoryId || !name || !desc || (!imageFile && !editMode) || !price || !serialNo || !manufactureDate || !warrantySupport || !condition || !color || !discount || !validFrom || !validTo) {
	    warningTostar("All fields are required.");
	    return false;
	  }

	  var formData = new FormData();
	  formData.append("categoryId", categoryId);
	  formData.append("subCategoryId", subcategoryId);
	  formData.append("productName", name);
	  formData.append("productDescription", desc);
	  formData.append("productPrice", price);
	  formData.append("productSerialNo", serialNo);
	  formData.append("productManufactureDate", manufactureDate);
	  formData.append("productWarrantySupport", warrantySupport);
	  formData.append("productCondition", condition);
	  formData.append("productColor", color);
	  formData.append("productDiscount", discount);
	  formData.append("productValidFrom", validFrom);
	  formData.append("productValidTo", validTo);
	  formData.append("productActive", editMode ? $('#productActive').is(':checked') : true);

	  if (imageFile) {
	    formData.append("productImage", imageFile);
	  }

	  var url = editMode ? '/api/product/update/' + editProductId : '/api/product/save';
	  var method = editMode ? 'POST' : 'POST';

	  $.ajax({
	    url: url,
	    type: method,
	    data: formData,
	    processData: false,
	    contentType: false,
	    success: function (response) {
	      successToaster(editMode ? "Product updated successfully!" : "Product saved successfully!");
	      $('.addmodal').modal('hide');
	      resetForm();
	      loadProductList();
	    },
	    error: function (xhr) {
			$('.addmodal').modal('show');

	      if (xhr.status === 400 && xhr.responseText) {
	        warningTostar(xhr.responseText); 
	      } else {
	        warningTostar("Error while saving.");
	      }
	      $('#productName').val('');
	    }
	  });
	});

  $('#product_table').on('click', '.edit-btn', function() {
      editProductId = $(this).data('id'); 
      editMode = true;
      editProduct(editProductId); 
  });

  $('#product_table').on('click', '.delete-btn', function() {
    var id = $(this).data('id');
    deleteProduct(id);
  });
});

function loadCategoryDropdown() {
  $.ajax({
    url: '/api/product/category/active',
    type: 'GET',
    success: function(list) {
		console.log(list)
      var $sel = $('#categoryDropdown');
      $sel.empty();
      for (var i=0; i<list.length; i++) {
		
        $sel.append('<option value='+list[i].id+'>'+list[i].name+'</option>');
      }
      $('.selectpicker').selectpicker('refresh');
    },
    error: function() {
      warningTostar("Cannot load categories.");
    }
  });
}

$('#categoryDropdown').on('change', function () {
    var selectedCategoryId = $(this).val();
    loadSubcategoryDropdownByCategory(selectedCategoryId);
});

function loadSubcategoryDropdownByCategory(categoryId) {
    if (!categoryId) {
        var $sel = $('#subcategoryDropdown');
        $sel.empty();
        $sel.append('<option value="">-- Select Subcategory --</option>');
        $('.selectpicker').selectpicker('refresh'); 
        return;  
    }
    $.ajax({
        url: '/api/product/subcategory/active/' + categoryId,
        type: 'GET',
        success: function (list) {
            var $sel = $('#subcategoryDropdown');
            $sel.empty();
            for (var i = 0; i < list.length; i++) {
                $sel.append('<option value="' + list[i].id + '">' + list[i].name + '</option>');
            }
            $('.selectpicker').selectpicker('refresh');
        },
        error: function () {
            warningTostar("Cannot load subcategories for selected category.");
        }
    });
}

function loadSubcategoryDropdown() {
  $.ajax({
    url: '/api/product/subcategory/active',
    type: 'GET',
    success: function(list) {
      var $sel = $('#subcategoryDropdown');
      $sel.empty();
      for (var i = 0; i < list.length; i++) {
        $sel.append('<option value="' + list[i].id + '">' + list[i].name + '</option>');
      }
      $('.selectpicker').selectpicker('refresh');
    },
    error: function() {
      warningTostar("Cannot load subcategories.");
    }
  });
}

function loadProductList() {
  $.ajax({
    url: '/api/product/list',
    type: 'GET',
    success: function(items) {
      if ($.fn.DataTable.isDataTable('#product_table')) {
        $('#product_table').DataTable().destroy();
      }

      var $tbody = $('#product_table tbody').empty();

      items.forEach(function(prod, index) {
        console.log("prod", prod);
        var badge = prod[3]
          ? '<span class="badge badge-success">Yes</span>'
          : '<span class="badge badge-danger">No</span>';

        var row = '<tr>'
          + '<td>'
            + '<a href="javascript:void(0)" onclick="editProduct(' + prod[0] + ')">'
              + '<i class="fas fa-edit text-success"></i>'
            + '</a> &nbsp;'
            + '<a href="javascript:void(0)" onclick="deleteProduct(' + prod[0] + ')">'
              + '<i class="far fa-trash-alt text-danger"></i>'
            + '</a>'
          + '</td>'
          + '<td>' + badge + '</td>'
		  + '<td class="text-center">'
		  +   '<a href="javascript:void(0)" data-toggle="popover" data-trigger="hover" data-html="true" data-placement="right"'
		  +     ' data-title="<img src=\'/images/' + prod[4] + '\' height=\'150\' class=\'border_radius6\'>">'
		  +     '<img src="/images/' + prod[4] + '" alt="Product Image" width="50" height="50" class="border_radius6">'
		  +   '</a>'
		  + '</td>'
          + '<td>' + prod[0] + '</td>'
          + '<td>' + prod[1] + '</td>'
          + '<td>' + prod[2] + '</td>'
          + '<td>' + prod[7] + '</td>'                 // category name
          + '<td>' + prod[5] + '</td>'
          + '<td>' + prod[6] + '</td>'
        + '</tr>';

        $tbody.append(row);
      });

      $('#product_table').DataTable({
        destroy: true,
        scrollResize: true,
        scrollX: true,
        scrollCollapse: true,
        paging: true,
        autoWidth: false,
        pageLength: 15,
        columnDefs: [{ targets: 0, orderable: false }],
        order: [[2, 'asc']],
        language: {
          paginate: {
            next: '<i class="fa fa-angle-double-right">',
            previous: '<i class="fa fa-angle-double-left">'
          }
        },
        dom:
          "<'row pl-0 pr-1'<'col-xl-9 col-lg-8 col-sm-8'pi>" +
          "<'col-xl-3 col-lg-4 col-sm-4'f>>" +
          "<'row pl-1 pr-1'<'col-xl-12 col-lg-12 col-sm-12'tr>>",
        buttons: [
          {
            extend: 'excelHtml5',
            title: 'Product_Export',
            className: 'd-none',
            exportOptions: { columns: [1, 2, 3, 4, 5, 6, 7] }
          }
        ]
      });
    },
    error: function() {
      warningTostar("Error loading products.");
    }
  });
}


function editProduct(id) {
  resetForm();

  $.ajax({
    url: '/api/product/' + id,
    type: 'GET',
    success: function(p) {
		
      $('#productName').val(p.productName);
      $('#productDescription').val(p.productDescription);
      $('#productPrice').val(p.productPrice);
      $('#start_date').val(p.productManufactureDate);
      $('#productSerialNo').val(p.productSerialNo);
      $('#productWarrantySupport').val(p.productWarrantySupport);
      $('#productDiscount').val(p.productDiscount);
      $('#validfrom_date').val(p.productValidFrom);
      $('#validto_date').val(p.productValidTo); 
      $('input[name="optradio"][value="' + p.productCondition + '"]').prop('checked', true);
	  
      var colors = p.productColor ? p.productColor.split(", ") : [];
      colors.forEach(function(color) {
        $('input[name="option1"][value="' + color + '"]').prop('checked', true);
      });
	  
      $('#categoryDropdown').val(p.categoryId).trigger('change');

      setTimeout(function () {
        $('#subcategoryDropdown').val(p.subCategoryId).trigger('change');
      }, 1000);

      $('#productActive').closest('.form-check').show();
      $('#productActive').prop('checked', p.productActive);
	  
	  if (p.productImage) {
	      $('#existingProductImage').val(p.productImage); // Hidden field for backend

	      $('.fileinput-filename').text(p.productImage); // दिखेगा grey box के अंदर
	      $('.fileinput').removeClass('fileinput-new').addClass('fileinput-exists');
	  } else {
	      $('#existingProductImage').val('');
	      $('.fileinput-filename').text('');
	      $('.fileinput').removeClass('fileinput-exists').addClass('fileinput-new');
	  }


      editMode = true;
      editProductId = p.productId;

      $('.addmodal').modal('show');
   },
    error: function() {
      warningTostar("Failed to fetch product details.");
    }
  });
}

function deleteProduct(id) {
  if (!confirm("Are you sure you want to delete this product?")) {
    return;
  }
  $.ajax({
    url: '/api/product/delete/' + id,
    type: 'DELETE',
    success: function() {
      successToaster("Product deleted successfully!");
      loadProductList();
    },
    error: function() {
      warningTostar("Error deleting product.");
    }
  });
}

function resetForm() {
  $('#categoryDropdown').val('').trigger('change');
  $('#subcategoryDropdown').empty().append('<option value="">-- Select Subcategory --</option>');
  $('#productName').val('');
  $('#productDescription').val('');
  $('#productPrice').val('');
  $('#productSerialNo').val('');
  $('#start_date').val('');
  $('#productWarrantySupport').val('');
  $('input[name="optradio"]').prop('checked', false);
  $('input[name="option1"]').prop('checked', false);
  $('#productDiscount').val('');
  $('#validfrom_date').val('');
  $('#validto_date').val('');
  $('#productActive').prop('checked', false);
  $('#productActive').closest('.form-check').hide(); 
  $('#productImage').val('');
  $('#productImage').attr('src', '').hide();
  $('.fileinput-filename').text('');
  $('.fileinput').removeClass('fileinput-exists').addClass('fileinput-new');
  $('#existingProductImage').val('');
  editMode = false;
  editProductId = null;
}

$("#close").click(function(){
  resetForm();
});

$("#cross").click(function(){
  resetForm();
});

function successToaster(msg) {
  $.toast({
    heading: 'Success',
    text: msg,
    icon: 'success',
    position: 'top-right',
    loaderBg: '#5ba035',
    hideAfter: 2000,
    stack: 6
  });
}

function warningTostar(msg) {
  $.toast({
    heading: 'Warning',
    text: msg,
    icon: 'warning',
    position: 'top-right',
    loaderBg: '#bf441d',
    hideAfter: 2000,
    stack: 6
  });
}