var table;
var editMode       = false;
var editSubcatId   = null;
var existingNames  = [];

$(document).ready(function() {
  $('#exportExcel').on('click', function () {
      var searchVal = $('.dataTables_filter input[type=search]').val();

      console.log("Search value: " + searchVal); // Debug line

      $.ajax({
          url: '/api/subcategory/export/excel',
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
              link.download = 'subcategory.xlsx';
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
  loadSubcategoryList();

  // Open Add modal
  $('.add-btn').click(function() {
    resetForm();
    $('.addmodal').modal('show');
    $('#active').closest('.form-check').hide();
  });

  // Validation: only alnum+space, name ≤28 chars
  $('#subcategoryName').on('keypress input', function(e) {
    var regex = /^[a-zA-Z0-9 ]*$/,
        char  = String.fromCharCode(e.which||e.charCode);
    if (!regex.test(char) || 
        ($(this).val().length >= 28 && e.type==='keypress')) {
      e.preventDefault(); return false;
    }
    if ($(this).val().length > 28) {
      $(this).val($(this).val().substr(0,28));
    }
  });

  // Validation: only alnum+space, desc ≤52 chars
  $('#subcategoryDescription').on('keypress input', function(e) {
    var regex = /^[a-zA-Z0-9 ]*$/,
        char  = String.fromCharCode(e.which||e.charCode);
    if (!regex.test(char) ||
        ($(this).val().length >= 52 && e.type==='keypress')) {
      e.preventDefault(); return false;
    }
    if ($(this).val().length > 52) {
      $(this).val($(this).val().substr(0,52));
    }
  });
  
  $('#toastr-success').click(function () {
      var categoryId = $('#categoryDropdown').val(); // categoryId use ho raha hai
      var name       = $('#subcategoryName').val().trim();
      var desc       = $('#subcategoryDescription').val().trim();

      // Validation
      if (!categoryId && !name && !desc) {
          warningTostar("Please fill all required fields.");
          return false;
      }
      if (!categoryId) {
          warningTostar("Please select a Category.");
          return false;
      }
      if (!name) {
          warningTostar("Please enter Sub-Category Name.");
          return false;
      }
      if (name.length < 2) {
          warningTostar("Name must be at least 2 characters.");
          return false;
      }
      if (!desc) {
          warningTostar("Please enter Description.");
          return false;
      }

      // Duplication check
      var dup = false;
      var inputName = name.toLowerCase().replace(/\s+/g, '');

      $('#subcategory_table tbody tr').each(function () {
          var existingName = $(this).find('td').eq(4).text().trim().toLowerCase().replace(/\s+/g, '');
          
          if (existingName === inputName) {
              if (editMode) {
                  var existingId = $(this).find('td').eq(2).text().trim();
                  if (existingId != editSubcatId) {
                      dup = true;
                      return false;
                  }
              } else {
                  dup = true;
                  return false;
              }
          }
      });

      if (dup) {
          warningTostar("Sub-Category Name already exists.");
          $('#subcategoryName').val('');
          $('#subcategoryName').focus();
          return false;
      }

      // Payload banaye
      var payload = {
          categoryId: categoryId,                    // backend expects ID
          subcategoryName: name,
          subcategoryDescription: desc,
          createdBy: 1,
          subcategoryActive: editMode ? $('#active').is(':checked') : true
      };

      if (editMode) {
          payload.subcategoryId = editSubcatId;
      }

      // AJAX call
      var method = editMode ? 'PUT' : 'POST';
      var url = editMode
                ? '/api/subcategory/update/' + editSubcatId
                : '/api/subcategory/save';

      $.ajax({
          url: url,
          type: method,
          contentType: 'application/json',
          data: JSON.stringify(payload),
          success: function () {
              successToaster(editMode
                  ? "Sub-Category updated successfully!"
                  : "Sub-Category saved successfully!");
              $('.addmodal').modal('hide');
              resetForm();
              loadSubcategoryList();
          },
          error: function () {
              warningTostar("Error while saving.");
          }
      });
  });
});


function loadCategoryDropdown() {
  $.ajax({
    url: '/api/subcategory/category/active',
    type: 'GET',
    success: function(list) {
      var $sel = $('#categoryDropdown');
      $sel.empty();
      $sel.append('<option value="">Select Category</option>');
      for (var i = 0; i < list.length; i++) {
        $sel.append('<option value="' + list[i].id + '">' + list[i].name + '</option>');
      }
      $('.selectpicker').selectpicker('refresh');
    },
    error: function() {
      warningTostar("Cannot load categories.");
    }
  });
}


function loadSubcategoryList() {
	
  $.ajax({
    url: '/api/subcategory/list',
    type: 'GET',
    success: function(items) {
		console.log(items)
      if ($.fn.DataTable.isDataTable('#subcategory_table')) {
        $('#subcategory_table').DataTable().destroy();
      }

      var $tbody = $('#subcategory_table tbody').empty();
      items.forEach(function(sc,index) {
		console.log(sc);
        var badge = sc[3]
          ? '<span class="badge badge-success">Yes</span>'
          : '<span class="badge badge-danger">No</span>';
		  
        var row = '<tr>'
          +'<td>'
            +'<a href="javascript:void(0)" onclick="editSubcategory('+sc[0]+')">'
              +'<i class="fas fa-edit text-success"></i>'
            +'</a> &nbsp;'
            +'<a href="javascript:void(0)" onclick="deleteSubcategory('+sc[0]+')">'
              +'<i class="far fa-trash-alt text-danger"></i>'
            +'</a>'
          +'</td>'
          +'<td>'+badge+'</td>'
          +'<td>'+sc[0]+'</td>'
          +'<td>'+sc[4]+'</td>'
          +'<td>'+sc[1]+'</td>'
          +'<td>'+sc[2]+'</td>'
        +'</tr>';
        $tbody.append(row);
      });

      table = $('#subcategory_table').DataTable({
        destroy: true,
        scrollX: true,
        paging: true,
        autoWidth: false,
        pageLength: 15,
        columnDefs: [{ targets:0, orderable:false }],
        order: [[2,'asc']],
        language: {
          paginate: {
            next:'<i class="fa fa-angle-double-right">',
            previous:'<i class="fa fa-angle-double-left">'
          }
        },
        dom:
          "<'row pl-0 pr-1'<'col-xl-9 col-lg-8 col-sm-8'pi>"
            + "<'col-xl-3 col-lg-4 col-sm-4'f>>"
          + "<'row pl-1 pr-1'<'col-xl-12 col-lg-12 col-sm-12'tr>>B",
        buttons:[
          {
            extend:'excelHtml5',
            title:'SubCategory_Export',
            className:'d-none',
            exportOptions:{ columns:[1,2,3,4,5] }
          }
        ]
      });
    },
    error: function() {
      warningTostar("Error loading sub-categories.");
    }
  });
}

function editSubcategory(id) {
  resetForm();
  $.ajax({
    url: '/api/subcategory/'+id,
    type: 'GET',
    success: function(sc) {
      $('#categoryDropdown').selectpicker('val', sc.categoryId);
      $('#subcategoryName').val(sc.subcategoryName);
      $('#subcategoryDescription').val(sc.subcategoryDescription);

      $('#active').closest('.form-check').show();
      $('#active').prop('checked', sc.subcategoryActive);

      editMode     = true;
      editSubcatId = sc.subcategoryId;
      $('.addmodal').modal('show');
    },
    error: function() {
      warningTostar("Failed to fetch details.");
    }
  });
}

function deleteSubcategory(id) {
	if (!confirm("Are you sure you want to delete this product?")) {
	    return;
	}
  $.ajax({
    url: '/api/subcategory/delete/'+id,
    type: 'DELETE',
    success: function() {
      successToaster("Deleted successfully!");
      loadSubcategoryList();
    },
    error: function() {
      warningTostar("Error deleting.");
    }
  });
}

function resetForm() {
  $('#categoryDropdown').selectpicker('val', '');
  $('#subcategoryName').val('');
  $('#subcategoryDescription').val('');
  $('#active').prop('checked', true)
              .closest('.form-check').hide();
  editMode = false;
  editSubcatId = null;
}

$("#close").click(function(){
  resetForm();
});

$("#cross").click(function(){
  resetForm();
});

function successToaster(msg){
  $.toast({
    heading:'Well done!',
    text: msg,
    position:'top-right',
    loaderBg:'#5ba035',
    icon:'success',
    hideAfter:3000,
    stack:1
  });
}

function warningTostar(msg){
  $.toast({
    heading:'Warning',
    text: msg,
    position:'top-right',
    icon:'warning',
    loaderBg:'#e5a111',
    stack:1
  });
}
